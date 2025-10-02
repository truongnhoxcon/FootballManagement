package com.example.FootballManagement.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class GoalDto {
    private Long goalId;
    private String playerName;
    private String teamName;
    private Integer minute;
    private Integer extraTime;
    private Boolean isOwnGoal;
    private Boolean isPenalty;
    private String assistPlayerName;
    private String description;
}


