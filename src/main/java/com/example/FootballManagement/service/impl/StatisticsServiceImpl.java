package com.example.FootballManagement.service.impl;

import com.example.FootballManagement.dto.PlayerStatisticsDto;
import com.example.FootballManagement.dto.TeamStandingDto;
import com.example.FootballManagement.entity.Match;
import com.example.FootballManagement.entity.Team;
import com.example.FootballManagement.enums.CardType;
import com.example.FootballManagement.service.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class StatisticsServiceImpl implements StatisticsService {

    private final TeamService teamService;
    private final PlayerService playerService;
    private final GoalService goalService;
    private final CardService cardService;
    private final MatchService matchService;

    @Override
    public List<TeamStandingDto> getLeagueTable() {
        // Build standings from finished matches to ensure points are up-to-date
        Map<Long, TeamStandingDto> teamIdToStanding = new HashMap<>();

        // Initialize standings for all teams
        for (Team team : teamService.getAllTeams()) {
            TeamStandingDto dto = new TeamStandingDto();
            dto.setTeamId(team.getId());
            dto.setTeamName(team.getName());
            dto.setMatchesPlayed(0);
            dto.setWins(0);
            dto.setDraws(0);
            dto.setLosses(0);
            dto.setGoalsFor(0);
            dto.setGoalsAgainst(0);
            dto.setGoalDifference(0);
            dto.setPoints(0);
            dto.setPosition(null);
            teamIdToStanding.put(team.getId(), dto);
        }

        // Aggregate over finished matches
        for (Match match : matchService.getFinishedMatches()) {
            if (match.getHomeTeam() == null || match.getAwayTeam() == null) continue;
            Team home = match.getHomeTeam();
            Team away = match.getAwayTeam();

            int homeScore = match.getHomeTeamScore() == null ? 0 : match.getHomeTeamScore();
            int awayScore = match.getAwayTeamScore() == null ? 0 : match.getAwayTeamScore();

            TeamStandingDto homeDto = teamIdToStanding.get(home.getId());
            TeamStandingDto awayDto = teamIdToStanding.get(away.getId());
            if (homeDto == null || awayDto == null) continue;

            // Matches played
            homeDto.setMatchesPlayed(homeDto.getMatchesPlayed() + 1);
            awayDto.setMatchesPlayed(awayDto.getMatchesPlayed() + 1);

            // Goals for/against
            homeDto.setGoalsFor(homeDto.getGoalsFor() + homeScore);
            homeDto.setGoalsAgainst(homeDto.getGoalsAgainst() + awayScore);
            awayDto.setGoalsFor(awayDto.getGoalsFor() + awayScore);
            awayDto.setGoalsAgainst(awayDto.getGoalsAgainst() + homeScore);

            // Result
            if (homeScore > awayScore) {
                homeDto.setWins(homeDto.getWins() + 1);
                awayDto.setLosses(awayDto.getLosses() + 1);
            } else if (homeScore < awayScore) {
                awayDto.setWins(awayDto.getWins() + 1);
                homeDto.setLosses(homeDto.getLosses() + 1);
            } else {
                homeDto.setDraws(homeDto.getDraws() + 1);
                awayDto.setDraws(awayDto.getDraws() + 1);
            }
        }

        // Finalize points and goal difference
        List<TeamStandingDto> standings = new ArrayList<>(teamIdToStanding.values());
        for (TeamStandingDto dto : standings) {
            int gd = (dto.getGoalsFor() != null ? dto.getGoalsFor() : 0)
                    - (dto.getGoalsAgainst() != null ? dto.getGoalsAgainst() : 0);
            dto.setGoalDifference(gd);
            int points = (dto.getWins() != null ? dto.getWins() : 0) * 3
                    + (dto.getDraws() != null ? dto.getDraws() : 0);
            dto.setPoints(points);
        }

        // Sort and assign positions
        standings.sort(Comparator
                .comparing(TeamStandingDto::getPoints, Comparator.nullsFirst(Comparator.naturalOrder())).reversed()
                .thenComparing(TeamStandingDto::getGoalDifference, Comparator.nullsFirst(Comparator.naturalOrder())).reversed()
                .thenComparing(TeamStandingDto::getGoalsFor, Comparator.nullsFirst(Comparator.naturalOrder())).reversed()
                .thenComparing(TeamStandingDto::getTeamName, Comparator.nullsFirst(Comparator.naturalOrder()))
        );

        int pos = 1;
        for (TeamStandingDto dto : standings) {
            dto.setPosition(pos++);
        }

        return standings;
    }

    @Override
    public List<PlayerStatisticsDto> getTopScorers(int limit) {
        return playerService.getTopScorers(limit);
    }

    @Override
    public List<Object[]> getGoalStatisticsByTeam() {
        return goalService.getGoalStatisticsByTeam();
    }

    @Override
    public Map<String, Integer> getTotalGoalsStatistics() {
        Map<String, Integer> stats = new HashMap<>();
        
        List<Object[]> teamGoals = getGoalStatisticsByTeam();
        int totalGoals = teamGoals.stream()
            .mapToInt(row -> ((Number) row[1]).intValue())
            .sum();
        
        int totalPenalties = goalService.getPenaltyGoals().size();
        int totalOwnGoals = goalService.getOwnGoals().size();
        int totalAssists = goalService.getGoalsWithAssists().size();
        
        stats.put("totalGoals", totalGoals);
        stats.put("totalPenalties", totalPenalties);
        stats.put("totalOwnGoals", totalOwnGoals);
        stats.put("totalAssists", totalAssists);
        stats.put("averageGoalsPerMatch", totalGoals / Math.max(1, matchService.getFinishedMatches().size()));
        
        return stats;
    }

    @Override
    public List<PlayerStatisticsDto> getPlayersWithMostCards(int limit) {
        return playerService.getPlayersWithMostCards(limit);
    }

    @Override
    public List<Object[]> getCardStatisticsByTeam() {
        return cardService.getCardStatisticsByTeam();
    }

    @Override
    public Map<String, Integer> getTotalCardsStatistics() {
        Map<String, Integer> stats = new HashMap<>();
        
        int totalYellowCards = cardService.getYellowCards().size();
        int totalRedCards = cardService.getRedCards().size();
        int totalCards = totalYellowCards + totalRedCards;
        
        stats.put("totalCards", totalCards);
        stats.put("totalYellowCards", totalYellowCards);
        stats.put("totalRedCards", totalRedCards);
        stats.put("averageCardsPerMatch", totalCards / Math.max(1, matchService.getFinishedMatches().size()));
        
        return stats;
    }

    @Override
    public Map<String, Object> getLeagueOverview() {
        Map<String, Object> overview = new HashMap<>();
        
        // Thống kê cơ bản
        overview.put("totalTeams", teamService.getAllTeams().size());
        overview.put("totalPlayers", playerService.getAllPlayers().size());
        overview.put("totalMatches", matchService.getAllMatches().size());
        overview.put("finishedMatches", matchService.getFinishedMatches().size());
        overview.put("upcomingMatches", matchService.getUpcomingMatches().size());
        
        // Thống kê bàn thắng
        overview.putAll(getTotalGoalsStatistics());
        
        // Thống kê thẻ phạt
        overview.putAll(getTotalCardsStatistics());
        
        // Top performers
        overview.put("topScorers", getTopScorers(5));
        overview.put("playersWithMostCards", getPlayersWithMostCards(5));
        
        return overview;
    }

    @Override
    public Map<String, Object> getTeamStatistics(Long teamId) {
        Map<String, Object> stats = new HashMap<>();
        
        TeamStandingDto standing = teamService.getTeamStanding(teamId);
        stats.put("standing", standing);
        
        Long playerCount = teamService.getTeamPlayerCount(teamId);
        stats.put("playerCount", playerCount);
        
        Long totalGoals = goalService.getGoalCountByTeam(teamId);
        stats.put("totalGoals", totalGoals);
        
        Long totalCards = cardService.getCardCountByTeam(teamId);
        stats.put("totalCards", totalCards);
        
        Long yellowCards = cardService.getCardCountByTeamIdAndCardType(teamId, CardType.YELLOW);
        Long redCards = cardService.getCardCountByTeamIdAndCardType(teamId, CardType.RED);
        stats.put("yellowCards", yellowCards);
        stats.put("redCards", redCards);
        
        List<PlayerStatisticsDto> teamPlayers = playerService.getAllPlayers().stream()
            .filter(player -> player.getTeam().getId().equals(teamId))
            .map(player -> playerService.getPlayerStatistics(player.getId()))
            .toList();
        stats.put("players", teamPlayers);
        
        return stats;
    }

    @Override
    public Map<String, Object> getPlayerStatistics(Long playerId) {
        Map<String, Object> stats = new HashMap<>();
        
        PlayerStatisticsDto playerStats = playerService.getPlayerStatistics(playerId);
        stats.put("basicStats", playerStats);
        
        Long goals = playerService.getPlayerGoalCount(playerId);
        Long cards = playerService.getPlayerCardCount(playerId);
        
        stats.put("totalGoals", goals);
        stats.put("totalCards", cards);
        
        Long yellowCards = cardService.getCardCountByPlayerAndType(playerId, CardType.YELLOW);
        Long redCards = cardService.getCardCountByPlayerAndType(playerId, CardType.RED);
        stats.put("yellowCards", yellowCards);
        stats.put("redCards", redCards);
        
        return stats;
    }

    @Override
    public List<Object[]> getMatchResultsSummary() {
        return matchService.getMatchResults().stream()
            .map(result -> new Object[]{
                result.getHomeTeamName(),
                result.getAwayTeamName(),
                result.getHomeTeamScore(),
                result.getAwayTeamScore(),
                result.getMatchDateTime(),
                result.getStadiumName()
            })
            .toList();
    }

    @Override
    public List<Object[]> getAttendanceStatistics() {
        return matchService.getFinishedMatches().stream()
            .filter(match -> match.getAttendance() != null)
            .map(match -> new Object[]{
                match.getStadium().getName(),
                match.getAttendance(),
                match.getMatchDateTime(),
                match.getHomeTeam().getName() + " vs " + match.getAwayTeam().getName()
            })
            .toList();
    }
}


