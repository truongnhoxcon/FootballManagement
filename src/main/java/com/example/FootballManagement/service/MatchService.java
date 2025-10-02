package com.example.FootballManagement.service;

import com.example.FootballManagement.dto.MatchResultDto;
import com.example.FootballManagement.entity.Match;
import com.example.FootballManagement.enums.MatchStatus;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface MatchService {
    
    // CRUD operations
    Match createMatch(Match match);
    Match updateMatch(Long id, Match match);
    void deleteMatch(Long id);
    Optional<Match> getMatchById(Long id);
    List<Match> getAllMatches();
    
    // Business operations
    List<Match> getMatchesByTeam(Long teamId);
    List<Match> getMatchesByStadium(Long stadiumId);
    List<Match> getMatchesByReferee(Long refereeId);
    List<Match> getMatchesByStatus(MatchStatus status);
    List<Match> getMatchesByRound(Integer round);
    List<Match> getMatchesByDateRange(LocalDateTime startDate, LocalDateTime endDate);
    List<Match> getUpcomingMatches();
    List<Match> getFinishedMatches();
    
    // Match management
    Match startMatch(Long matchId);
    Match finishMatch(Long matchId);
    Match updateScore(Long matchId, Integer homeScore, Integer awayScore);
    Match addPlayerToMatch(Long matchId, Long playerId, boolean isHomeTeam);
    Match removePlayerFromMatch(Long matchId, Long playerId);
    
    // Statistics and results
    List<MatchResultDto> getMatchResults();
    MatchResultDto getMatchResult(Long matchId);
    List<Match> getMatchesBetweenTeams(Long team1Id, Long team2Id);
    
    // Validation
    void validateMatchData(Match match);
    boolean canDeleteMatch(Long matchId);
    boolean isMatchTimeValid(LocalDateTime matchTime);
}


