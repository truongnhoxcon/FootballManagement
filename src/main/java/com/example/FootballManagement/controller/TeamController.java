package com.example.FootballManagement.controller;

import com.example.FootballManagement.dto.ApiResponse;
import com.example.FootballManagement.dto.TeamStandingDto;
import com.example.FootballManagement.entity.Team;
import com.example.FootballManagement.service.TeamService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/teams")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class TeamController {

    private final TeamService teamService;

    @GetMapping
    public ResponseEntity<ApiResponse<List<Team>>> getAllTeams() {
        List<Team> teams = teamService.getAllTeams();
        return ResponseEntity.ok(ApiResponse.success("Lấy danh sách đội bóng thành công", teams));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<Team>> getTeamById(@PathVariable Long id) {
        Team team = teamService.getTeamById(id)
            .orElseThrow(() -> new com.example.FootballManagement.exception.ResourceNotFoundException("Đội bóng", "id", id));
        return ResponseEntity.ok(ApiResponse.success("Lấy thông tin đội bóng thành công", team));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<Team>> createTeam(@Valid @RequestBody Team team) {
        Team createdTeam = teamService.createTeam(team);
        return ResponseEntity.status(HttpStatus.CREATED)
            .body(ApiResponse.success("Tạo đội bóng thành công", createdTeam));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<Team>> updateTeam(@PathVariable Long id, @Valid @RequestBody Team team) {
        Team updatedTeam = teamService.updateTeam(id, team);
        return ResponseEntity.ok(ApiResponse.success("Cập nhật đội bóng thành công", updatedTeam));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteTeam(@PathVariable Long id) {
        teamService.deleteTeam(id);
        return ResponseEntity.ok(ApiResponse.success("Xóa đội bóng thành công", null));
    }

    @GetMapping("/search")
    public ResponseEntity<ApiResponse<List<Team>>> searchTeams(@RequestParam String name) {
        List<Team> teams = teamService.searchTeamsByName(name);
        return ResponseEntity.ok(ApiResponse.success("Tìm kiếm đội bóng thành công", teams));
    }

    @GetMapping("/by-stadium/{stadiumId}")
    public ResponseEntity<ApiResponse<List<Team>>> getTeamsByStadium(@PathVariable Long stadiumId) {
        List<Team> teams = teamService.getTeamsByStadium(stadiumId);
        return ResponseEntity.ok(ApiResponse.success("Lấy danh sách đội theo sân thành công", teams));
    }

    @GetMapping("/by-coach/{coachId}")
    public ResponseEntity<ApiResponse<Team>> getTeamByCoach(@PathVariable Long coachId) {
        Team team = teamService.getTeamByCoach(coachId)
            .orElseThrow(() -> new com.example.FootballManagement.exception.ResourceNotFoundException("Đội bóng", "huấn luyện viên", coachId));
        return ResponseEntity.ok(ApiResponse.success("Lấy đội theo huấn luyện viên thành công", team));
    }

    @GetMapping("/standings")
    public ResponseEntity<ApiResponse<List<TeamStandingDto>>> getLeagueStandings() {
        List<TeamStandingDto> standings = teamService.getLeagueStandings();
        return ResponseEntity.ok(ApiResponse.success("Lấy bảng xếp hạng thành công", standings));
    }

    @GetMapping("/{id}/standing")
    public ResponseEntity<ApiResponse<TeamStandingDto>> getTeamStanding(@PathVariable Long id) {
        TeamStandingDto standing = teamService.getTeamStanding(id);
        return ResponseEntity.ok(ApiResponse.success("Lấy thông tin xếp hạng đội thành công", standing));
    }

    @GetMapping("/{id}/points")
    public ResponseEntity<ApiResponse<Long>> getTeamPoints(@PathVariable Long id) {
        Long points = teamService.getTeamPoints(id);
        return ResponseEntity.ok(ApiResponse.success("Lấy điểm số đội thành công", points));
    }

    @GetMapping("/{id}/player-count")
    public ResponseEntity<ApiResponse<Long>> getTeamPlayerCount(@PathVariable Long id) {
        Long count = teamService.getTeamPlayerCount(id);
        return ResponseEntity.ok(ApiResponse.success("Lấy số lượng cầu thủ thành công", count));
    }
}


