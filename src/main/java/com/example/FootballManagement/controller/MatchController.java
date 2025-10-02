package com.example.FootballManagement.controller;

import com.example.FootballManagement.dto.ApiResponse;
import com.example.FootballManagement.dto.MatchResultDto;
import com.example.FootballManagement.entity.Match;
import com.example.FootballManagement.enums.MatchStatus;
import com.example.FootballManagement.service.MatchService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/matches")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class MatchController {

    private final MatchService matchService;

    @GetMapping
    public ResponseEntity<ApiResponse<List<Match>>> getAllMatches() {
        List<Match> matches = matchService.getAllMatches();
        return ResponseEntity.ok(ApiResponse.success("Lấy danh sách trận đấu thành công", matches));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<Match>> getMatchById(@PathVariable Long id) {
        Match match = matchService.getMatchById(id)
            .orElseThrow(() -> new com.example.FootballManagement.exception.ResourceNotFoundException("Trận đấu", "id", id));
        return ResponseEntity.ok(ApiResponse.success("Lấy thông tin trận đấu thành công", match));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<Match>> createMatch(@Valid @RequestBody Match match) {
        Match createdMatch = matchService.createMatch(match);
        return ResponseEntity.status(HttpStatus.CREATED)
            .body(ApiResponse.success("Tạo trận đấu thành công", createdMatch));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<Match>> updateMatch(@PathVariable Long id, @Valid @RequestBody Match match) {
        Match updatedMatch = matchService.updateMatch(id, match);
        return ResponseEntity.ok(ApiResponse.success("Cập nhật trận đấu thành công", updatedMatch));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteMatch(@PathVariable Long id) {
        matchService.deleteMatch(id);
        return ResponseEntity.ok(ApiResponse.success("Xóa trận đấu thành công", null));
    }

    @GetMapping("/by-team/{teamId}")
    public ResponseEntity<ApiResponse<List<Match>>> getMatchesByTeam(@PathVariable Long teamId) {
        List<Match> matches = matchService.getMatchesByTeam(teamId);
        return ResponseEntity.ok(ApiResponse.success("Lấy danh sách trận đấu theo đội thành công", matches));
    }

    @GetMapping("/by-stadium/{stadiumId}")
    public ResponseEntity<ApiResponse<List<Match>>> getMatchesByStadium(@PathVariable Long stadiumId) {
        List<Match> matches = matchService.getMatchesByStadium(stadiumId);
        return ResponseEntity.ok(ApiResponse.success("Lấy danh sách trận đấu theo sân thành công", matches));
    }

    @GetMapping("/by-referee/{refereeId}")
    public ResponseEntity<ApiResponse<List<Match>>> getMatchesByReferee(@PathVariable Long refereeId) {
        List<Match> matches = matchService.getMatchesByReferee(refereeId);
        return ResponseEntity.ok(ApiResponse.success("Lấy danh sách trận đấu theo trọng tài thành công", matches));
    }

    @GetMapping("/by-status/{status}")
    public ResponseEntity<ApiResponse<List<Match>>> getMatchesByStatus(@PathVariable MatchStatus status) {
        List<Match> matches = matchService.getMatchesByStatus(status);
        return ResponseEntity.ok(ApiResponse.success("Lấy danh sách trận đấu theo trạng thái thành công", matches));
    }

    @GetMapping("/by-round/{round}")
    public ResponseEntity<ApiResponse<List<Match>>> getMatchesByRound(@PathVariable Integer round) {
        List<Match> matches = matchService.getMatchesByRound(round);
        return ResponseEntity.ok(ApiResponse.success("Lấy danh sách trận đấu theo vòng thành công", matches));
    }

    @GetMapping("/by-date-range")
    public ResponseEntity<ApiResponse<List<Match>>> getMatchesByDateRange(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endDate) {
        List<Match> matches = matchService.getMatchesByDateRange(startDate, endDate);
        return ResponseEntity.ok(ApiResponse.success("Lấy danh sách trận đấu theo khoảng thời gian thành công", matches));
    }

    @GetMapping("/upcoming")
    public ResponseEntity<ApiResponse<List<Match>>> getUpcomingMatches() {
        List<Match> matches = matchService.getUpcomingMatches();
        return ResponseEntity.ok(ApiResponse.success("Lấy danh sách trận đấu sắp tới thành công", matches));
    }

    @GetMapping("/finished")
    public ResponseEntity<ApiResponse<List<Match>>> getFinishedMatches() {
        List<Match> matches = matchService.getFinishedMatches();
        return ResponseEntity.ok(ApiResponse.success("Lấy danh sách trận đấu đã kết thúc thành công", matches));
    }

    @PostMapping("/{id}/start")
    public ResponseEntity<ApiResponse<Match>> startMatch(@PathVariable Long id) {
        Match match = matchService.startMatch(id);
        return ResponseEntity.ok(ApiResponse.success("Bắt đầu trận đấu thành công", match));
    }

    @PostMapping("/{id}/finish")
    public ResponseEntity<ApiResponse<Match>> finishMatch(@PathVariable Long id) {
        Match match = matchService.finishMatch(id);
        return ResponseEntity.ok(ApiResponse.success("Kết thúc trận đấu thành công", match));
    }

    @PutMapping("/{id}/score")
    public ResponseEntity<ApiResponse<Match>> updateScore(
            @PathVariable Long id,
            @RequestParam Integer homeScore,
            @RequestParam Integer awayScore) {
        Match match = matchService.updateScore(id, homeScore, awayScore);
        return ResponseEntity.ok(ApiResponse.success("Cập nhật tỷ số thành công", match));
    }

    @PostMapping("/{matchId}/players/{playerId}")
    public ResponseEntity<ApiResponse<Match>> addPlayerToMatch(
            @PathVariable Long matchId,
            @PathVariable Long playerId,
            @RequestParam boolean isHomeTeam) {
        Match match = matchService.addPlayerToMatch(matchId, playerId, isHomeTeam);
        return ResponseEntity.ok(ApiResponse.success("Thêm cầu thủ vào trận đấu thành công", match));
    }

    @DeleteMapping("/{matchId}/players/{playerId}")
    public ResponseEntity<ApiResponse<Match>> removePlayerFromMatch(
            @PathVariable Long matchId,
            @PathVariable Long playerId) {
        Match match = matchService.removePlayerFromMatch(matchId, playerId);
        return ResponseEntity.ok(ApiResponse.success("Xóa cầu thủ khỏi trận đấu thành công", match));
    }

    @GetMapping("/results")
    public ResponseEntity<ApiResponse<List<MatchResultDto>>> getMatchResults() {
        List<MatchResultDto> results = matchService.getMatchResults();
        return ResponseEntity.ok(ApiResponse.success("Lấy kết quả trận đấu thành công", results));
    }

    @GetMapping("/{id}/result")
    public ResponseEntity<ApiResponse<MatchResultDto>> getMatchResult(@PathVariable Long id) {
        MatchResultDto result = matchService.getMatchResult(id);
        return ResponseEntity.ok(ApiResponse.success("Lấy kết quả trận đấu thành công", result));
    }

    @GetMapping("/between-teams")
    public ResponseEntity<ApiResponse<List<Match>>> getMatchesBetweenTeams(
            @RequestParam Long team1Id,
            @RequestParam Long team2Id) {
        List<Match> matches = matchService.getMatchesBetweenTeams(team1Id, team2Id);
        return ResponseEntity.ok(ApiResponse.success("Lấy danh sách trận đấu giữa hai đội thành công", matches));
    }
}


