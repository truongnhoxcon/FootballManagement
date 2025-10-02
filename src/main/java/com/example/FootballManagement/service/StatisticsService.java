package com.example.FootballManagement.service;

import com.example.FootballManagement.dto.PlayerStatisticsDto;
import com.example.FootballManagement.dto.TeamStandingDto;

import java.util.List;
import java.util.Map;

public interface StatisticsService {
    
    // Bảng xếp hạng
    List<TeamStandingDto> getLeagueTable();
    
    // Thống kê ghi bàn
    List<PlayerStatisticsDto> getTopScorers(int limit);
    List<Object[]> getGoalStatisticsByTeam();
    Map<String, Integer> getTotalGoalsStatistics();
    
    // Thống kê thẻ phạt
    List<PlayerStatisticsDto> getPlayersWithMostCards(int limit);
    List<Object[]> getCardStatisticsByTeam();
    Map<String, Integer> getTotalCardsStatistics();
    
    // Thống kê tổng quan
    Map<String, Object> getLeagueOverview();
    Map<String, Object> getTeamStatistics(Long teamId);
    Map<String, Object> getPlayerStatistics(Long playerId);
    
    // Báo cáo
    List<Object[]> getMatchResultsSummary();
    List<Object[]> getAttendanceStatistics();
}


