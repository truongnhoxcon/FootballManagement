package com.example.FootballManagement.dto;

import com.example.FootballManagement.enums.CardType;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CardDto {
    private Long cardId;
    private String playerName;
    private String teamName;
    private CardType cardType;
    private Integer minute;
    private Integer extraTime;
    private String reason;
}


