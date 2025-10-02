package com.example.FootballManagement.controller;

import com.example.FootballManagement.dto.ApiResponse;
import com.example.FootballManagement.enums.CardType;
import com.example.FootballManagement.enums.Position;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/management")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class ManagementController {

    @GetMapping("/enums/positions")
    public ResponseEntity<ApiResponse<List<Position>>> getPositions() {
        List<Position> positions = Arrays.asList(Position.values());
        return ResponseEntity.ok(ApiResponse.success("Lấy danh sách vị trí cầu thủ thành công", positions));
    }

    @GetMapping("/enums/card-types")
    public ResponseEntity<ApiResponse<List<CardType>>> getCardTypes() {
        List<CardType> cardTypes = Arrays.asList(CardType.values());
        return ResponseEntity.ok(ApiResponse.success("Lấy danh sách loại thẻ phạt thành công", cardTypes));
    }

    @GetMapping("/enums/match-statuses")
    public ResponseEntity<ApiResponse<List<com.example.FootballManagement.enums.MatchStatus>>> getMatchStatuses() {
        List<com.example.FootballManagement.enums.MatchStatus> statuses = 
            Arrays.asList(com.example.FootballManagement.enums.MatchStatus.values());
        return ResponseEntity.ok(ApiResponse.success("Lấy danh sách trạng thái trận đấu thành công", statuses));
    }

    @GetMapping("/system-info")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getSystemInfo() {
        Map<String, Object> systemInfo = new HashMap<>();
        systemInfo.put("applicationName", "Football Management System");
        systemInfo.put("version", "1.0.0");
        systemInfo.put("description", "Hệ thống quản lý giải vô địch bóng đá");
        systemInfo.put("developer", "Football Management Team");
        systemInfo.put("apiVersion", "v1");
        
        return ResponseEntity.ok(ApiResponse.success("Lấy thông tin hệ thống thành công", systemInfo));
    }

    @GetMapping("/health")
    public ResponseEntity<ApiResponse<Map<String, String>>> healthCheck() {
        Map<String, String> health = new HashMap<>();
        health.put("status", "UP");
        health.put("message", "Hệ thống hoạt động bình thường");
        health.put("timestamp", java.time.LocalDateTime.now().toString());
        
        return ResponseEntity.ok(ApiResponse.success("Kiểm tra sức khỏe hệ thống thành công", health));
    }

    @GetMapping("/api-endpoints")
    public ResponseEntity<ApiResponse<Map<String, List<String>>>> getApiEndpoints() {
        Map<String, List<String>> endpoints = new HashMap<>();
        
        endpoints.put("Teams", Arrays.asList(
            "GET /api/teams - Lấy danh sách đội bóng",
            "POST /api/teams - Tạo đội bóng mới",
            "GET /api/teams/{id} - Lấy thông tin đội bóng",
            "PUT /api/teams/{id} - Cập nhật đội bóng",
            "DELETE /api/teams/{id} - Xóa đội bóng",
            "GET /api/teams/standings - Bảng xếp hạng"
        ));
        
        endpoints.put("Players", Arrays.asList(
            "GET /api/players - Lấy danh sách cầu thủ",
            "POST /api/players - Tạo cầu thủ mới",
            "GET /api/players/{id} - Lấy thông tin cầu thủ",
            "PUT /api/players/{id} - Cập nhật cầu thủ",
            "DELETE /api/players/{id} - Xóa cầu thủ",
            "GET /api/players/top-scorers - Vua phá lưới"
        ));
        
        endpoints.put("Matches", Arrays.asList(
            "GET /api/matches - Lấy danh sách trận đấu",
            "POST /api/matches - Tạo trận đấu mới",
            "GET /api/matches/{id} - Lấy thông tin trận đấu",
            "PUT /api/matches/{id} - Cập nhật trận đấu",
            "POST /api/matches/{id}/start - Bắt đầu trận đấu",
            "POST /api/matches/{id}/finish - Kết thúc trận đấu"
        ));
        
        endpoints.put("Statistics", Arrays.asList(
            "GET /api/statistics/league-table - Bảng xếp hạng",
            "GET /api/statistics/league-overview - Tổng quan giải đấu",
            "GET /api/statistics/team/{id} - Thống kê đội bóng",
            "GET /api/statistics/player/{id} - Thống kê cầu thủ"
        ));
        
        return ResponseEntity.ok(ApiResponse.success("Lấy danh sách API endpoints thành công", endpoints));
    }
}


