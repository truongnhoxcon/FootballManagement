package com.example.FootballManagement.controller;

import com.example.FootballManagement.dto.ApiResponse;
import com.example.FootballManagement.entity.Match;
import com.example.FootballManagement.entity.Player;
import com.example.FootballManagement.repository.MatchRepository;
import com.example.FootballManagement.repository.PlayerRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/debug")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class DebugController {

    private final PlayerRepository playerRepository;
    private final MatchRepository matchRepository;

    @GetMapping("/check-goal-validation")
    public ResponseEntity<ApiResponse<Map<String, Object>>> checkGoalValidation(
            @RequestParam Long playerId,
            @RequestParam Long matchId) {
        
        Map<String, Object> result = new HashMap<>();
        
        // Get player
        Player player = playerRepository.findById(playerId).orElse(null);
        if (player == null) {
            result.put("error", "Player not found");
            return ResponseEntity.ok(ApiResponse.success("Debug info", result));
        }
        
        // Get match
        Match match = matchRepository.findById(matchId).orElse(null);
        if (match == null) {
            result.put("error", "Match not found");
            return ResponseEntity.ok(ApiResponse.success("Debug info", result));
        }
        
        // Player info
        Map<String, Object> playerInfo = new HashMap<>();
        playerInfo.put("id", player.getId());
        playerInfo.put("name", player.getName());
        playerInfo.put("team", player.getTeam() != null ? player.getTeam().getName() : "NULL");
        playerInfo.put("teamId", player.getTeam() != null ? player.getTeam().getId() : "NULL");
        result.put("player", playerInfo);
        
        // Match info
        Map<String, Object> matchInfo = new HashMap<>();
        matchInfo.put("id", match.getId());
        matchInfo.put("homeTeam", match.getHomeTeam() != null ? match.getHomeTeam().getName() : "NULL");
        matchInfo.put("homeTeamId", match.getHomeTeam() != null ? match.getHomeTeam().getId() : "NULL");
        matchInfo.put("awayTeam", match.getAwayTeam() != null ? match.getAwayTeam().getName() : "NULL");
        matchInfo.put("awayTeamId", match.getAwayTeam() != null ? match.getAwayTeam().getId() : "NULL");
        matchInfo.put("status", match.getStatus());
        result.put("match", matchInfo);
        
        // Validation check
        boolean isValid = false;
        String validationMessage = "";
        
        if (player.getTeam() == null) {
            validationMessage = "Player has no team assigned";
        } else if (match.getHomeTeam() == null || match.getAwayTeam() == null) {
            validationMessage = "Match has no teams assigned";
        } else {
            Long playerTeamId = player.getTeam().getId();
            Long homeTeamId = match.getHomeTeam().getId();
            Long awayTeamId = match.getAwayTeam().getId();
            
            if (playerTeamId.equals(homeTeamId)) {
                isValid = true;
                validationMessage = "Player belongs to HOME team - OK";
            } else if (playerTeamId.equals(awayTeamId)) {
                isValid = true;
                validationMessage = "Player belongs to AWAY team - OK";
            } else {
                validationMessage = String.format(
                    "Player team ID (%d) does NOT match home team ID (%d) or away team ID (%d)",
                    playerTeamId, homeTeamId, awayTeamId
                );
            }
        }
        
        result.put("isValid", isValid);
        result.put("validationMessage", validationMessage);
        
        return ResponseEntity.ok(ApiResponse.success("Debug info", result));
    }
}


