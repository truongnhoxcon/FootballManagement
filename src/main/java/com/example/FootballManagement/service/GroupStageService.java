package com.example.FootballManagement.service;

import com.example.FootballManagement.entity.*;
import com.example.FootballManagement.enums.MatchStatus;
import com.example.FootballManagement.exception.ResourceNotFoundException;
import com.example.FootballManagement.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;

@Service
@RequiredArgsConstructor
public class GroupStageService {
    private final GroupStageRepository groupStageRepository;
    private final GroupTeamRepository groupTeamRepository;
    private final GroupMatchRepository groupMatchRepository;
    private final TeamRepository teamRepository;

    public List<GroupStage> getAllGroups() { return groupStageRepository.findAll(); }

    public GroupStage createGroup(String name) { return groupStageRepository.save(new GroupStage(null, name)); }

    public GroupStage updateGroup(Long id, String name) {
        GroupStage g = groupStageRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Bảng đấu", "id", id));
        g.setName(name);
        return groupStageRepository.save(g);
    }

    @Transactional
    public void deleteGroup(Long id) {
        groupMatchRepository.findByGroupStage_Id(id).forEach(m -> groupMatchRepository.deleteById(m.getId()));
        groupTeamRepository.findByGroupStage_Id(id).forEach(gt -> groupTeamRepository.deleteById(gt.getId()));
        groupStageRepository.deleteById(id);
    }

    public List<GroupTeam> getGroupTeams(Long groupId) {
        return groupTeamRepository.findByGroupStage_Id(groupId);
    }

    @Transactional
    public GroupTeam addTeamToGroup(Long groupId, Long teamId) {
        GroupStage group = groupStageRepository.findById(groupId)
            .orElseThrow(() -> new ResourceNotFoundException("Bảng đấu", "id", groupId));
        Team team = teamRepository.findById(teamId)
            .orElseThrow(() -> new ResourceNotFoundException("Đội bóng", "id", teamId));
        return groupTeamRepository.findByGroupStageAndTeam(group, team)
            .orElseGet(() -> groupTeamRepository.save(new GroupTeam(null, group, team, 0,0,0,0)));
    }

    @Transactional
    public void removeTeamFromGroup(Long groupTeamId) {
        groupTeamRepository.deleteById(groupTeamId);
    }

    @Transactional
    public GroupTeam updateGroupTeamStats(Long groupTeamId, Integer points, Integer gf, Integer ga, Integer played) {
        GroupTeam gt = groupTeamRepository.findById(groupTeamId)
            .orElseThrow(() -> new ResourceNotFoundException("Đội trong bảng", "id", groupTeamId));
        if (points != null) gt.setPoints(points);
        if (gf != null) gt.setGoalsFor(gf);
        if (ga != null) gt.setGoalsAgainst(ga);
        if (played != null) gt.setMatchesPlayed(played);
        return groupTeamRepository.save(gt);
    }

    public List<GroupMatch> getGroupMatches(Long groupId) { return groupMatchRepository.findByGroupStage_Id(groupId); }

    @Transactional
    public List<GroupMatch> generateRoundRobinSchedule(Long groupId, LocalDateTime startAt) {
        GroupStage group = groupStageRepository.findById(groupId)
            .orElseThrow(() -> new ResourceNotFoundException("Bảng đấu", "id", groupId));
        List<GroupTeam> groupTeams = groupTeamRepository.findByGroupStage_Id(groupId);
        List<Team> teams = new ArrayList<>();
        for (GroupTeam gt : groupTeams) teams.add(gt.getTeam());
        if (teams.size() < 2) return Collections.emptyList();

        List<GroupMatch> created = new ArrayList<>();
        // Standard round-robin pairings (single round)
        for (int i = 0; i < teams.size(); i++) {
            for (int j = i + 1; j < teams.size(); j++) {
                GroupMatch m = new GroupMatch();
                m.setGroupStage(group);
                m.setHomeTeam(teams.get(i));
                m.setAwayTeam(teams.get(j));
                m.setMatchDateTime(startAt.plusDays(created.size()));
                m.setStatus(MatchStatus.SCHEDULED);
                m.setHomeScore(0);
                m.setAwayScore(0);
                created.add(groupMatchRepository.save(m));
            }
        }
        return created;
    }

    @Transactional
    public GroupMatch updateGroupMatchResult(Long matchId, Integer homeScore, Integer awayScore) {
        GroupMatch m = groupMatchRepository.findById(matchId)
            .orElseThrow(() -> new ResourceNotFoundException("Trận bảng", "id", matchId));
        if (homeScore != null) m.setHomeScore(homeScore);
        if (awayScore != null) m.setAwayScore(awayScore);
        m.setStatus(MatchStatus.FINISHED);
        groupMatchRepository.save(m);

        // Update standings
        applyResultToStandings(m);
        return m;
    }

    private void applyResultToStandings(GroupMatch m) {
        GroupStage g = m.getGroupStage();
        Map<Long, GroupTeam> teamIdToGt = new HashMap<>();
        for (GroupTeam gt : groupTeamRepository.findByGroupStage_Id(g.getId())) {
            teamIdToGt.put(gt.getTeam().getId(), gt);
        }
        GroupTeam home = teamIdToGt.get(m.getHomeTeam().getId());
        GroupTeam away = teamIdToGt.get(m.getAwayTeam().getId());
        if (home == null || away == null) return;

        home.setMatchesPlayed(home.getMatchesPlayed() + 1);
        away.setMatchesPlayed(away.getMatchesPlayed() + 1);
        home.setGoalsFor(home.getGoalsFor() + m.getHomeScore());
        home.setGoalsAgainst(home.getGoalsAgainst() + m.getAwayScore());
        away.setGoalsFor(away.getGoalsFor() + m.getAwayScore());
        away.setGoalsAgainst(away.getGoalsAgainst() + m.getHomeScore());

        if (m.getHomeScore() > m.getAwayScore()) {
            home.setPoints(home.getPoints() + 3);
        } else if (m.getHomeScore() < m.getAwayScore()) {
            away.setPoints(away.getPoints() + 3);
        } else {
            home.setPoints(home.getPoints() + 1);
            away.setPoints(away.getPoints() + 1);
        }
        groupTeamRepository.save(home);
        groupTeamRepository.save(away);
    }

    public List<GroupTeam> getStandings(Long groupId) {
        List<GroupTeam> gts = groupTeamRepository.findByGroupStage_Id(groupId);
        gts.sort((a,b) -> {
            int p = Integer.compare(b.getPoints(), a.getPoints());
            if (p != 0) return p;
            int gdA = a.getGoalsFor() - a.getGoalsAgainst();
            int gdB = b.getGoalsFor() - b.getGoalsAgainst();
            int gd = Integer.compare(gdB, gdA);
            if (gd != 0) return gd;
            return Integer.compare(b.getGoalsFor(), a.getGoalsFor());
        });
        return gts;
    }

    public List<Team> getKnockoutQualified(Long groupId, int topN) {
        List<GroupTeam> s = getStandings(groupId);
        List<Team> qualified = new ArrayList<>();
        for (int i = 0; i < Math.min(topN, s.size()); i++) {
            qualified.add(s.get(i).getTeam());
        }
        return qualified;
    }
}


