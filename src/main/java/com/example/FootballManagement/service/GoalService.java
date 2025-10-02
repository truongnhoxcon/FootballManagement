package com.example.FootballManagement.service;

import com.example.FootballManagement.dto.GoalDto;
import com.example.FootballManagement.entity.Goal;

import java.util.List;
import java.util.Optional;

public interface GoalService {
    
    // CRUD operations
    Goal createGoal(Goal goal);
    Goal updateGoal(Long id, Goal goal);
    void deleteGoal(Long id);
    Optional<Goal> getGoalById(Long id);
    List<Goal> getAllGoals();
    
    // Business operations
    List<Goal> getGoalsByPlayer(Long playerId);
    List<Goal> getGoalsByMatch(Long matchId);
    List<Goal> getGoalsByTeam(Long teamId);
    List<Goal> getPenaltyGoals();
    List<Goal> getOwnGoals();
    List<Goal> getGoalsWithAssists();
    
    // Statistics
    List<GoalDto> getGoalStatistics();
    List<Object[]> getTopScorers();
    List<Object[]> getTopAssisters();
    List<Object[]> getGoalStatisticsByTeam();
    Long getGoalCountByPlayer(Long playerId);
    Long getGoalCountByTeam(Long teamId);
    
    // Validation
    void validateGoalData(Goal goal);
    boolean canDeleteGoal(Long goalId);
}


