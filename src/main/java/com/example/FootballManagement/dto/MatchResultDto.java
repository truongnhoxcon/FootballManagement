package com.example.FootballManagement.dto;

import com.example.FootballManagement.enums.MatchStatus;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class MatchResultDto {
    private Long matchId;
    private LocalDateTime matchDateTime;
    private String homeTeamName;
    private String awayTeamName;
    private Integer homeTeamScore;
    private Integer awayTeamScore;
    private String stadiumName;
    private String refereeName;
    private MatchStatus status;
    private Integer attendance;
    private Integer round;
    private List<GoalDto> goals;
    private List<CardDto> cards;
}


