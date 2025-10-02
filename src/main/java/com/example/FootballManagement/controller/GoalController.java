package com.example.FootballManagement.controller;

import com.example.FootballManagement.dto.ApiResponse;
import com.example.FootballManagement.dto.GoalDto;
import com.example.FootballManagement.entity.Goal;
import com.example.FootballManagement.service.GoalService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/goals")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class GoalController {

    private final GoalService goalService;

    @GetMapping
    public ResponseEntity<ApiResponse<List<Goal>>> getAllGoals() {
        List<Goal> goals = goalService.getAllGoals();
        return ResponseEntity.ok(ApiResponse.success("Lấy danh sách bàn thắng thành công", goals));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<Goal>> getGoalById(@PathVariable Long id) {
        Goal goal = goalService.getGoalById(id)
            .orElseThrow(() -> new com.example.FootballManagement.exception.ResourceNotFoundException("Bàn thắng", "id", id));
        return ResponseEntity.ok(ApiResponse.success("Lấy thông tin bàn thắng thành công", goal));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<Goal>> createGoal(@Valid @RequestBody Goal goal) {
        Goal createdGoal = goalService.createGoal(goal);
        return ResponseEntity.status(HttpStatus.CREATED)
            .body(ApiResponse.success("Tạo bàn thắng thành công", createdGoal));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<Goal>> updateGoal(@PathVariable Long id, @Valid @RequestBody Goal goal) {
        Goal updatedGoal = goalService.updateGoal(id, goal);
        return ResponseEntity.ok(ApiResponse.success("Cập nhật bàn thắng thành công", updatedGoal));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteGoal(@PathVariable Long id) {
        goalService.deleteGoal(id);
        return ResponseEntity.ok(ApiResponse.success("Xóa bàn thắng thành công", null));
    }

    @GetMapping("/by-player/{playerId}")
    public ResponseEntity<ApiResponse<List<Goal>>> getGoalsByPlayer(@PathVariable Long playerId) {
        List<Goal> goals = goalService.getGoalsByPlayer(playerId);
        return ResponseEntity.ok(ApiResponse.success("Lấy danh sách bàn thắng theo cầu thủ thành công", goals));
    }

    @GetMapping("/by-match/{matchId}")
    public ResponseEntity<ApiResponse<List<Goal>>> getGoalsByMatch(@PathVariable Long matchId) {
        List<Goal> goals = goalService.getGoalsByMatch(matchId);
        return ResponseEntity.ok(ApiResponse.success("Lấy danh sách bàn thắng theo trận đấu thành công", goals));
    }

    @GetMapping("/by-team/{teamId}")
    public ResponseEntity<ApiResponse<List<Goal>>> getGoalsByTeam(@PathVariable Long teamId) {
        List<Goal> goals = goalService.getGoalsByTeam(teamId);
        return ResponseEntity.ok(ApiResponse.success("Lấy danh sách bàn thắng theo đội thành công", goals));
    }

    @GetMapping("/penalties")
    public ResponseEntity<ApiResponse<List<Goal>>> getPenaltyGoals() {
        List<Goal> goals = goalService.getPenaltyGoals();
        return ResponseEntity.ok(ApiResponse.success("Lấy danh sách bàn thắng penalty thành công", goals));
    }

    @GetMapping("/own-goals")
    public ResponseEntity<ApiResponse<List<Goal>>> getOwnGoals() {
        List<Goal> goals = goalService.getOwnGoals();
        return ResponseEntity.ok(ApiResponse.success("Lấy danh sách bàn thắng phản lưới nhà thành công", goals));
    }

    @GetMapping("/with-assists")
    public ResponseEntity<ApiResponse<List<Goal>>> getGoalsWithAssists() {
        List<Goal> goals = goalService.getGoalsWithAssists();
        return ResponseEntity.ok(ApiResponse.success("Lấy danh sách bàn thắng có kiến tạo thành công", goals));
    }

    @GetMapping("/statistics")
    public ResponseEntity<ApiResponse<List<GoalDto>>> getGoalStatistics() {
        List<GoalDto> statistics = goalService.getGoalStatistics();
        return ResponseEntity.ok(ApiResponse.success("Lấy thống kê bàn thắng thành công", statistics));
    }

    @GetMapping("/top-scorers")
    public ResponseEntity<ApiResponse<List<Object[]>>> getTopScorers() {
        List<Object[]> topScorers = goalService.getTopScorers();
        return ResponseEntity.ok(ApiResponse.success("Lấy danh sách vua phá lưới thành công", topScorers));
    }

    @GetMapping("/top-assisters")
    public ResponseEntity<ApiResponse<List<Object[]>>> getTopAssisters() {
        List<Object[]> topAssisters = goalService.getTopAssisters();
        return ResponseEntity.ok(ApiResponse.success("Lấy danh sách vua kiến tạo thành công", topAssisters));
    }

    @GetMapping("/statistics-by-team")
    public ResponseEntity<ApiResponse<List<Object[]>>> getGoalStatisticsByTeam() {
        List<Object[]> statistics = goalService.getGoalStatisticsByTeam();
        return ResponseEntity.ok(ApiResponse.success("Lấy thống kê bàn thắng theo đội thành công", statistics));
    }

    @GetMapping("/count/player/{playerId}")
    public ResponseEntity<ApiResponse<Long>> getGoalCountByPlayer(@PathVariable Long playerId) {
        Long count = goalService.getGoalCountByPlayer(playerId);
        return ResponseEntity.ok(ApiResponse.success("Lấy số bàn thắng của cầu thủ thành công", count));
    }

    @GetMapping("/count/team/{teamId}")
    public ResponseEntity<ApiResponse<Long>> getGoalCountByTeam(@PathVariable Long teamId) {
        Long count = goalService.getGoalCountByTeam(teamId);
        return ResponseEntity.ok(ApiResponse.success("Lấy số bàn thắng của đội thành công", count));
    }
}


