package com.example.FootballManagement.service.impl;

import com.example.FootballManagement.dto.TeamStandingDto;
import com.example.FootballManagement.entity.Team;
import com.example.FootballManagement.exception.BusinessRuleException;
import com.example.FootballManagement.exception.DuplicateResourceException;
import com.example.FootballManagement.exception.ResourceNotFoundException;
import com.example.FootballManagement.repository.MatchRepository;
import com.example.FootballManagement.repository.TeamRepository;
import com.example.FootballManagement.service.TeamService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Transactional
public class TeamServiceImpl implements TeamService {

    private final TeamRepository teamRepository;
    private final MatchRepository matchRepository;

    @Override
    public Team createTeam(Team team) {
        validateTeamData(team);
        
        if (isTeamNameExists(team.getName())) {
            throw new DuplicateResourceException("Đội bóng", "tên", team.getName());
        }
        
        return teamRepository.save(team);
    }

    @Override
    public Team updateTeam(Long id, Team team) {
        Team existingTeam = teamRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Đội bóng", "id", id));
        
        // Kiểm tra tên đội nếu thay đổi
        if (!existingTeam.getName().equals(team.getName()) && isTeamNameExists(team.getName())) {
            throw new DuplicateResourceException("Đội bóng", "tên", team.getName());
        }
        
        validateTeamData(team);
        
        existingTeam.setName(team.getName());
        existingTeam.setFoundedDate(team.getFoundedDate());
        existingTeam.setLogo(team.getLogo());
        existingTeam.setDescription(team.getDescription());
        existingTeam.setCoach(team.getCoach());
        existingTeam.setHomeStadium(team.getHomeStadium());
        
        return teamRepository.save(existingTeam);
    }

    @Override
    public void deleteTeam(Long id) {
        Team team = teamRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Đội bóng", "id", id));
        
        if (!canDeleteTeam(id)) {
            throw new BusinessRuleException("Không thể xóa đội bóng đã tham gia trận đấu");
        }
        
        teamRepository.delete(team);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Team> getTeamById(Long id) {
        return teamRepository.findById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Team> getAllTeams() {
        return teamRepository.findAllByOrderByNameAsc();
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Team> getTeamByName(String name) {
        return teamRepository.findByName(name);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Team> searchTeamsByName(String name) {
        return teamRepository.findByNameContainingIgnoreCase(name);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Team> getTeamsByStadium(Long stadiumId) {
        return teamRepository.findByHomeStadiumId(stadiumId);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Team> getTeamByCoach(Long coachId) {
        return teamRepository.findByCoachId(coachId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<TeamStandingDto> getLeagueStandings() {
        List<Team> teams = teamRepository.findAll();
        List<TeamStandingDto> standings = new ArrayList<>();
        
        for (Team team : teams) {
            TeamStandingDto standing = calculateTeamStanding(team);
            standings.add(standing);
        }
        
        // Sắp xếp theo điểm số, hiệu số, số bàn thắng
        standings.sort(Comparator
            .comparing(TeamStandingDto::getPoints).reversed()
            .thenComparing(TeamStandingDto::getGoalDifference).reversed()
            .thenComparing(TeamStandingDto::getGoalsFor).reversed());
        
        // Gán vị trí
        for (int i = 0; i < standings.size(); i++) {
            standings.get(i).setPosition(i + 1);
        }
        
        return standings;
    }

    @Override
    @Transactional(readOnly = true)
    public TeamStandingDto getTeamStanding(Long teamId) {
        Team team = teamRepository.findById(teamId)
            .orElseThrow(() -> new ResourceNotFoundException("Đội bóng", "id", teamId));
        
        return calculateTeamStanding(team);
    }

    @Override
    @Transactional(readOnly = true)
    public Long getTeamPoints(Long teamId) {
        Long points = matchRepository.calculateTeamPoints(teamId);
        return points != null ? points : 0L;
    }

    @Override
    @Transactional(readOnly = true)
    public Long getTeamPlayerCount(Long teamId) {
        return teamRepository.countPlayersByTeamId(teamId);
    }

    @Override
    @Transactional(readOnly = true)
    public boolean isTeamNameExists(String name) {
        return teamRepository.existsByName(name);
    }

    @Override
    @Transactional(readOnly = true)
    public boolean canDeleteTeam(Long teamId) {
        Object[] stats = matchRepository.getTeamStatistics(teamId);
        return stats[0] == null && stats[1] == null && stats[2] == null;
    }

    @Override
    public void validateTeamData(Team team) {
        if (team.getName() == null || team.getName().trim().isEmpty()) {
            throw new BusinessRuleException("Tên đội không được để trống");
        }
        
        if (team.getHomeStadium() == null) {
            throw new BusinessRuleException("Sân nhà không được để trống");
        }
        
        if (team.getCoach() == null) {
            throw new BusinessRuleException("Huấn luyện viên không được để trống");
        }
    }

    private TeamStandingDto calculateTeamStanding(Team team) {
        try {
            Object[] stats = matchRepository.getTeamStatistics(team.getId());
            Long points = getTeamPoints(team.getId());
            
            // Tính toán thống kê từ kết quả truy vấn với null-safe
            Integer wins = (stats != null && stats.length > 0 && stats[0] != null) 
                ? ((Number) stats[0]).intValue() : 0;
            Integer draws = (stats != null && stats.length > 1 && stats[1] != null) 
                ? ((Number) stats[1]).intValue() : 0;
            Integer losses = (stats != null && stats.length > 2 && stats[2] != null) 
                ? ((Number) stats[2]).intValue() : 0;
            Integer matchesPlayed = wins + draws + losses;
            
            // Tính goalsFor và goalsAgainst - simplified for now
            Integer goalsFor = 0;
            Integer goalsAgainst = 0;
            Integer goalDifference = goalsFor - goalsAgainst;
            
            Integer totalPoints = (points != null) ? points.intValue() : 0;
            
            return new TeamStandingDto(
                team.getId(),
                team.getName(),
                matchesPlayed,
                wins,
                draws,
                losses,
                goalsFor,
                goalsAgainst,
                goalDifference,
                totalPoints,
                0 // Position sẽ được set sau khi sắp xếp
            );
        } catch (Exception e) {
            // Fallback: Return empty standing if error
            return new TeamStandingDto(
                team.getId(),
                team.getName(),
                0, 0, 0, 0, 0, 0, 0, 0, 0
            );
        }
    }
}
