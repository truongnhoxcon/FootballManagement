package com.example.FootballManagement.service;

import com.example.FootballManagement.dto.PlayerStatisticsDto;
import com.example.FootballManagement.entity.Player;
import com.example.FootballManagement.enums.Position;

import java.util.List;
import java.util.Optional;

public interface PlayerService {
    
    // CRUD operations
    Player createPlayer(Player player);
    Player updatePlayer(Long id, Player player);
    void deletePlayer(Long id);
    Optional<Player> getPlayerById(Long id);
    List<Player> getAllPlayers();
    
    // Business operations
    List<Player> searchPlayersByName(String name);
    List<Player> getPlayersByTeam(Long teamId);
    List<Player> getPlayersByPosition(Position position);
    List<Player> getPlayersByTeamAndPosition(Long teamId, Position position);
    Optional<Player> getPlayerByJerseyNumberAndTeam(Integer jerseyNumber, Long teamId);
    List<Player> getPlayersByNationality(String nationality);
    
    // Statistics
    List<PlayerStatisticsDto> getPlayerStatistics();
    PlayerStatisticsDto getPlayerStatistics(Long playerId);
    List<PlayerStatisticsDto> getTopScorers(int limit);
    List<PlayerStatisticsDto> getPlayersWithMostCards(int limit);
    Long getPlayerGoalCount(Long playerId);
    Long getPlayerCardCount(Long playerId);
    
    // Validation
    boolean isJerseyNumberAvailable(Integer jerseyNumber, Long teamId);
    void validatePlayerData(Player player);
    boolean canDeletePlayer(Long playerId);
}


