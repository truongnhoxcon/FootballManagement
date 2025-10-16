package com.example.FootballManagement.controller;

import com.example.FootballManagement.dto.ApiResponse;
import com.example.FootballManagement.entity.*;
import com.example.FootballManagement.service.GroupStageService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/groups")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class GroupStageController {

    private final GroupStageService groupStageService;

    @GetMapping
    public ResponseEntity<ApiResponse<List<GroupStage>>> getAllGroups() {
        return ResponseEntity.ok(ApiResponse.success("Lấy danh sách bảng đấu thành công", groupStageService.getAllGroups()));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<GroupStage>> createGroup(@RequestBody Map<String, String> body) {
        GroupStage created = groupStageService.createGroup(body.get("name"));
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.success("Tạo bảng đấu thành công", created));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<GroupStage>> updateGroup(@PathVariable Long id, @RequestBody Map<String, String> body) {
        GroupStage updated = groupStageService.updateGroup(id, body.get("name"));
        return ResponseEntity.ok(ApiResponse.success("Cập nhật bảng đấu thành công", updated));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteGroup(@PathVariable Long id) {
        groupStageService.deleteGroup(id);
        return ResponseEntity.ok(ApiResponse.success("Xóa bảng đấu thành công", null));
    }

    // Group teams
    @GetMapping("/{groupId}/teams")
    public ResponseEntity<ApiResponse<List<GroupTeam>>> getGroupTeams(@PathVariable Long groupId) {
        return ResponseEntity.ok(ApiResponse.success("Lấy danh sách đội trong bảng thành công", groupStageService.getGroupTeams(groupId)));
    }

    @PostMapping("/{groupId}/teams/{teamId}")
    public ResponseEntity<ApiResponse<GroupTeam>> addTeam(@PathVariable Long groupId, @PathVariable Long teamId) {
        GroupTeam gt = groupStageService.addTeamToGroup(groupId, teamId);
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.success("Thêm đội vào bảng thành công", gt));
    }

    @DeleteMapping("/teams/{groupTeamId}")
    public ResponseEntity<ApiResponse<Void>> removeTeam(@PathVariable Long groupTeamId) {
        groupStageService.removeTeamFromGroup(groupTeamId);
        return ResponseEntity.ok(ApiResponse.success("Xóa đội khỏi bảng thành công", null));
    }

    @PutMapping("/teams/{groupTeamId}")
    public ResponseEntity<ApiResponse<GroupTeam>> updateTeamStats(@PathVariable Long groupTeamId,
            @RequestBody Map<String, Integer> body) {
        GroupTeam updated = groupStageService.updateGroupTeamStats(groupTeamId, body.get("points"), body.get("goalsFor"), body.get("goalsAgainst"), body.get("matchesPlayed"));
        return ResponseEntity.ok(ApiResponse.success("Cập nhật thông tin đội trong bảng thành công", updated));
    }

    // Matches
    @GetMapping("/{groupId}/matches")
    public ResponseEntity<ApiResponse<List<GroupMatch>>> getGroupMatches(@PathVariable Long groupId) {
        return ResponseEntity.ok(ApiResponse.success("Lấy lịch thi đấu bảng thành công", groupStageService.getGroupMatches(groupId)));
    }

    @PostMapping("/{groupId}/generate-schedule")
    public ResponseEntity<ApiResponse<List<GroupMatch>>> generateSchedule(@PathVariable Long groupId) {
        List<GroupMatch> matches = groupStageService.generateRoundRobinSchedule(groupId, LocalDateTime.now().plusDays(1));
        return ResponseEntity.ok(ApiResponse.success("Tạo lịch thi đấu thành công", matches));
    }

    @PutMapping("/matches/{matchId}/result")
    public ResponseEntity<ApiResponse<GroupMatch>> updateResult(@PathVariable Long matchId, @RequestBody Map<String, Integer> body) {
        GroupMatch updated = groupStageService.updateGroupMatchResult(matchId, body.get("homeScore"), body.get("awayScore"));
        return ResponseEntity.ok(ApiResponse.success("Cập nhật kết quả trận đấu thành công", updated));
    }

    // Standings
    @GetMapping("/{groupId}/standings")
    public ResponseEntity<ApiResponse<List<GroupTeam>>> getStandings(@PathVariable Long groupId) {
        return ResponseEntity.ok(ApiResponse.success("Lấy BXH bảng thành công", groupStageService.getStandings(groupId)));
    }

    // Knockout qualification
    @GetMapping("/{groupId}/qualified")
    public ResponseEntity<ApiResponse<List<Team>>> getQualified(@PathVariable Long groupId, @RequestParam(defaultValue = "2") int top) {
        return ResponseEntity.ok(ApiResponse.success("Lấy đội đi tiếp thành công", groupStageService.getKnockoutQualified(groupId, top)));
    }
}


