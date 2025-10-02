package com.example.FootballManagement.service.impl;

import com.example.FootballManagement.dto.PlayerStatisticsDto;
import com.example.FootballManagement.dto.TeamStandingDto;
import com.example.FootballManagement.enums.CardType;
import com.example.FootballManagement.service.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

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
        return teamService.getLeagueStandings();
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


