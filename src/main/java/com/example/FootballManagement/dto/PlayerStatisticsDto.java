package com.example.FootballManagement.dto;

import com.example.FootballManagement.enums.Position;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class PlayerStatisticsDto {
    private Long playerId;
    private String playerName;
    private String teamName;
    private Position position;
    private Integer jerseyNumber;
    private Integer goals;
    private Integer assists;
    private Integer yellowCards;
    private Integer redCards;
    private Integer matchesPlayed;
}


