package com.example.FootballManagement.controller;

import com.example.FootballManagement.dto.ApiResponse;
import com.example.FootballManagement.dto.PlayerStatisticsDto;
import com.example.FootballManagement.dto.TeamStandingDto;
import com.example.FootballManagement.service.StatisticsService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/statistics")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class StatisticsController {

    private final StatisticsService statisticsService;

    @GetMapping("/league-table")
    public ResponseEntity<ApiResponse<List<TeamStandingDto>>> getLeagueTable() {
        List<TeamStandingDto> leagueTable = statisticsService.getLeagueTable();
        return ResponseEntity.ok(ApiResponse.success("Lấy bảng xếp hạng thành công", leagueTable));
    }

    @GetMapping("/top-scorers")
    public ResponseEntity<ApiResponse<List<PlayerStatisticsDto>>> getTopScorers(
            @RequestParam(defaultValue = "10") int limit) {
        List<PlayerStatisticsDto> topScorers = statisticsService.getTopScorers(limit);
        return ResponseEntity.ok(ApiResponse.success("Lấy danh sách vua phá lưới thành công", topScorers));
    }

    @GetMapping("/goals/by-team")
    public ResponseEntity<ApiResponse<List<Object[]>>> getGoalStatisticsByTeam() {
        List<Object[]> statistics = statisticsService.getGoalStatisticsByTeam();
        return ResponseEntity.ok(ApiResponse.success("Lấy thống kê bàn thắng theo đội thành công", statistics));
    }

    @GetMapping("/goals/total")
    public ResponseEntity<ApiResponse<Map<String, Integer>>> getTotalGoalsStatistics() {
        Map<String, Integer> statistics = statisticsService.getTotalGoalsStatistics();
        return ResponseEntity.ok(ApiResponse.success("Lấy tổng thống kê bàn thắng thành công", statistics));
    }

    @GetMapping("/cards/most-cards")
    public ResponseEntity<ApiResponse<List<PlayerStatisticsDto>>> getPlayersWithMostCards(
            @RequestParam(defaultValue = "10") int limit) {
        List<PlayerStatisticsDto> playersWithMostCards = statisticsService.getPlayersWithMostCards(limit);
        return ResponseEntity.ok(ApiResponse.success("Lấy danh sách cầu thủ nhiều thẻ nhất thành công", playersWithMostCards));
    }

    @GetMapping("/cards/by-team")
    public ResponseEntity<ApiResponse<List<Object[]>>> getCardStatisticsByTeam() {
        List<Object[]> statistics = statisticsService.getCardStatisticsByTeam();
        return ResponseEntity.ok(ApiResponse.success("Lấy thống kê thẻ phạt theo đội thành công", statistics));
    }

    @GetMapping("/cards/total")
    public ResponseEntity<ApiResponse<Map<String, Integer>>> getTotalCardsStatistics() {
        Map<String, Integer> statistics = statisticsService.getTotalCardsStatistics();
        return ResponseEntity.ok(ApiResponse.success("Lấy tổng thống kê thẻ phạt thành công", statistics));
    }

    @GetMapping("/league-overview")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getLeagueOverview() {
        Map<String, Object> overview = statisticsService.getLeagueOverview();
        return ResponseEntity.ok(ApiResponse.success("Lấy tổng quan giải đấu thành công", overview));
    }

    @GetMapping("/team/{teamId}")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getTeamStatistics(@PathVariable Long teamId) {
        Map<String, Object> statistics = statisticsService.getTeamStatistics(teamId);
        return ResponseEntity.ok(ApiResponse.success("Lấy thống kê đội bóng thành công", statistics));
    }

    @GetMapping("/player/{playerId}")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getPlayerStatistics(@PathVariable Long playerId) {
        Map<String, Object> statistics = statisticsService.getPlayerStatistics(playerId);
        return ResponseEntity.ok(ApiResponse.success("Lấy thống kê cầu thủ thành công", statistics));
    }

    @GetMapping("/matches/results-summary")
    public ResponseEntity<ApiResponse<List<Object[]>>> getMatchResultsSummary() {
        List<Object[]> summary = statisticsService.getMatchResultsSummary();
        return ResponseEntity.ok(ApiResponse.success("Lấy tóm tắt kết quả trận đấu thành công", summary));
    }

    @GetMapping("/matches/attendance")
    public ResponseEntity<ApiResponse<List<Object[]>>> getAttendanceStatistics() {
        List<Object[]> statistics = statisticsService.getAttendanceStatistics();
        return ResponseEntity.ok(ApiResponse.success("Lấy thống kê khán giả thành công", statistics));
    }
}


