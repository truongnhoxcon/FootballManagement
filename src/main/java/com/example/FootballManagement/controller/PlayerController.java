package com.example.FootballManagement.controller;

import com.example.FootballManagement.dto.ApiResponse;
import com.example.FootballManagement.dto.PlayerStatisticsDto;
import com.example.FootballManagement.entity.Player;
import com.example.FootballManagement.enums.Position;
import com.example.FootballManagement.service.PlayerService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/players")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class PlayerController {

    private final PlayerService playerService;

    @GetMapping
    public ResponseEntity<ApiResponse<List<Player>>> getAllPlayers() {
        List<Player> players = playerService.getAllPlayers();
        return ResponseEntity.ok(ApiResponse.success("Lấy danh sách cầu thủ thành công", players));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<Player>> getPlayerById(@PathVariable Long id) {
        Player player = playerService.getPlayerById(id)
            .orElseThrow(() -> new com.example.FootballManagement.exception.ResourceNotFoundException("Cầu thủ", "id", id));
        return ResponseEntity.ok(ApiResponse.success("Lấy thông tin cầu thủ thành công", player));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<Player>> createPlayer(@Valid @RequestBody Player player) {
        Player createdPlayer = playerService.createPlayer(player);
        return ResponseEntity.status(HttpStatus.CREATED)
            .body(ApiResponse.success("Tạo cầu thủ thành công", createdPlayer));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<Player>> updatePlayer(@PathVariable Long id, @Valid @RequestBody Player player) {
        Player updatedPlayer = playerService.updatePlayer(id, player);
        return ResponseEntity.ok(ApiResponse.success("Cập nhật cầu thủ thành công", updatedPlayer));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deletePlayer(@PathVariable Long id) {
        playerService.deletePlayer(id);
        return ResponseEntity.ok(ApiResponse.success("Xóa cầu thủ thành công", null));
    }

    @GetMapping("/search")
    public ResponseEntity<ApiResponse<List<Player>>> searchPlayers(@RequestParam String name) {
        List<Player> players = playerService.searchPlayersByName(name);
        return ResponseEntity.ok(ApiResponse.success("Tìm kiếm cầu thủ thành công", players));
    }

    @GetMapping("/by-team/{teamId}")
    public ResponseEntity<ApiResponse<List<Player>>> getPlayersByTeam(@PathVariable Long teamId) {
        List<Player> players = playerService.getPlayersByTeam(teamId);
        return ResponseEntity.ok(ApiResponse.success("Lấy danh sách cầu thủ theo đội thành công", players));
    }

    @GetMapping("/by-position/{position}")
    public ResponseEntity<ApiResponse<List<Player>>> getPlayersByPosition(@PathVariable Position position) {
        List<Player> players = playerService.getPlayersByPosition(position);
        return ResponseEntity.ok(ApiResponse.success("Lấy danh sách cầu thủ theo vị trí thành công", players));
    }

    @GetMapping("/by-team-and-position")
    public ResponseEntity<ApiResponse<List<Player>>> getPlayersByTeamAndPosition(
            @RequestParam Long teamId, @RequestParam Position position) {
        List<Player> players = playerService.getPlayersByTeamAndPosition(teamId, position);
        return ResponseEntity.ok(ApiResponse.success("Lấy danh sách cầu thủ theo đội và vị trí thành công", players));
    }

    @GetMapping("/by-nationality/{nationality}")
    public ResponseEntity<ApiResponse<List<Player>>> getPlayersByNationality(@PathVariable String nationality) {
        List<Player> players = playerService.getPlayersByNationality(nationality);
        return ResponseEntity.ok(ApiResponse.success("Lấy danh sách cầu thủ theo quốc tịch thành công", players));
    }

    @GetMapping("/statistics")
    public ResponseEntity<ApiResponse<List<PlayerStatisticsDto>>> getPlayerStatistics() {
        List<PlayerStatisticsDto> statistics = playerService.getPlayerStatistics();
        return ResponseEntity.ok(ApiResponse.success("Lấy thống kê cầu thủ thành công", statistics));
    }

    @GetMapping("/{id}/statistics")
    public ResponseEntity<ApiResponse<PlayerStatisticsDto>> getPlayerStatistics(@PathVariable Long id) {
        PlayerStatisticsDto statistics = playerService.getPlayerStatistics(id);
        return ResponseEntity.ok(ApiResponse.success("Lấy thống kê cầu thủ thành công", statistics));
    }

    @GetMapping("/top-scorers")
    public ResponseEntity<ApiResponse<List<PlayerStatisticsDto>>> getTopScorers(
            @RequestParam(defaultValue = "10") int limit) {
        List<PlayerStatisticsDto> topScorers = playerService.getTopScorers(limit);
        return ResponseEntity.ok(ApiResponse.success("Lấy danh sách vua phá lưới thành công", topScorers));
    }

    @GetMapping("/most-cards")
    public ResponseEntity<ApiResponse<List<PlayerStatisticsDto>>> getPlayersWithMostCards(
            @RequestParam(defaultValue = "10") int limit) {
        List<PlayerStatisticsDto> playersWithMostCards = playerService.getPlayersWithMostCards(limit);
        return ResponseEntity.ok(ApiResponse.success("Lấy danh sách cầu thủ nhiều thẻ nhất thành công", playersWithMostCards));
    }

    @GetMapping("/{id}/goals")
    public ResponseEntity<ApiResponse<Long>> getPlayerGoalCount(@PathVariable Long id) {
        Long goalCount = playerService.getPlayerGoalCount(id);
        return ResponseEntity.ok(ApiResponse.success("Lấy số bàn thắng cầu thủ thành công", goalCount));
    }

    @GetMapping("/{id}/cards")
    public ResponseEntity<ApiResponse<Long>> getPlayerCardCount(@PathVariable Long id) {
        Long cardCount = playerService.getPlayerCardCount(id);
        return ResponseEntity.ok(ApiResponse.success("Lấy số thẻ phạt cầu thủ thành công", cardCount));
    }

    @GetMapping("/check-jersey")
    public ResponseEntity<ApiResponse<Boolean>> checkJerseyNumberAvailability(
            @RequestParam Integer jerseyNumber, @RequestParam Long teamId) {
        boolean available = playerService.isJerseyNumberAvailable(jerseyNumber, teamId);
        return ResponseEntity.ok(ApiResponse.success("Kiểm tra số áo thành công", available));
    }
}


