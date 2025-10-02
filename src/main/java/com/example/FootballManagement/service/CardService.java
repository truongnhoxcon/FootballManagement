package com.example.FootballManagement.service;

import com.example.FootballManagement.dto.CardDto;
import com.example.FootballManagement.entity.Card;
import com.example.FootballManagement.enums.CardType;

import java.util.List;
import java.util.Optional;

public interface CardService {
    
    // CRUD operations
    Card createCard(Card card);
    Card updateCard(Long id, Card card);
    void deleteCard(Long id);
    Optional<Card> getCardById(Long id);
    List<Card> getAllCards();
    
    // Business operations
    List<Card> getCardsByPlayer(Long playerId);
    List<Card> getCardsByMatch(Long matchId);
    List<Card> getCardsByTeam(Long teamId);
    List<Card> getCardsByType(CardType cardType);
    List<Card> getYellowCards();
    List<Card> getRedCards();
    
    // Statistics
    List<CardDto> getCardStatistics();
    List<Object[]> getPlayersWithMostCards();
    List<Object[]> getCardStatisticsByTeam();
    Long getCardCountByPlayer(Long playerId);
    Long getCardCountByTeam(Long teamId);
    Long getCardCountByPlayerAndType(Long playerId, CardType cardType);
    Long getCardCountByTeamIdAndCardType(Long teamId, CardType cardType);
    
    // Validation
    void validateCardData(Card card);
    boolean canDeleteCard(Long cardId);
}
