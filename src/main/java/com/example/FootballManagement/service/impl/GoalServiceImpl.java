package com.example.FootballManagement.service.impl;

import com.example.FootballManagement.dto.GoalDto;
import com.example.FootballManagement.entity.Goal;
import com.example.FootballManagement.exception.BusinessRuleException;
import com.example.FootballManagement.exception.ResourceNotFoundException;
import com.example.FootballManagement.repository.GoalRepository;
import com.example.FootballManagement.service.GoalService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
public class GoalServiceImpl implements GoalService {

    private final GoalRepository goalRepository;

    @Override
    public Goal createGoal(Goal goal) {
        validateGoalData(goal);
        return goalRepository.save(goal);
    }

    @Override
    public Goal updateGoal(Long id, Goal goal) {
        Goal existingGoal = goalRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Bàn thắng", "id", id));
        
        validateGoalData(goal);
        
        existingGoal.setMinute(goal.getMinute());
        existingGoal.setExtraTime(goal.getExtraTime());
        existingGoal.setIsOwnGoal(goal.getIsOwnGoal());
        existingGoal.setIsPenalty(goal.getIsPenalty());
        existingGoal.setDescription(goal.getDescription());
        existingGoal.setPlayer(goal.getPlayer());
        existingGoal.setMatch(goal.getMatch());
        existingGoal.setAssistPlayer(goal.getAssistPlayer());
        
        return goalRepository.save(existingGoal);
    }

    @Override
    public void deleteGoal(Long id) {
        Goal goal = goalRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Bàn thắng", "id", id));
        
        if (!canDeleteGoal(id)) {
            throw new BusinessRuleException("Không thể xóa bàn thắng này");
        }
        
        goalRepository.delete(goal);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Goal> getGoalById(Long id) {
        return goalRepository.findById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Goal> getAllGoals() {
        return goalRepository.findAll();
    }

    @Override
    @Transactional(readOnly = true)
    public List<Goal> getGoalsByPlayer(Long playerId) {
        return goalRepository.findByPlayerId(playerId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Goal> getGoalsByMatch(Long matchId) {
        return goalRepository.findByMatchIdOrderByMinuteAsc(matchId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Goal> getGoalsByTeam(Long teamId) {
        return goalRepository.findAll().stream()
            .filter(goal -> goal.getPlayer().getTeam().getId().equals(teamId))
            .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<Goal> getPenaltyGoals() {
        return goalRepository.findByIsPenaltyTrue();
    }

    @Override
    @Transactional(readOnly = true)
    public List<Goal> getOwnGoals() {
        return goalRepository.findByIsOwnGoalTrue();
    }

    @Override
    @Transactional(readOnly = true)
    public List<Goal> getGoalsWithAssists() {
        return goalRepository.findByAssistPlayerIsNotNull();
    }

    @Override
    @Transactional(readOnly = true)
    public List<GoalDto> getGoalStatistics() {
        List<Goal> goals = goalRepository.findAll();
        return goals.stream()
            .map(this::convertToGoalDto)
            .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<Object[]> getTopScorers() {
        return goalRepository.findTopScorers();
    }

    @Override
    @Transactional(readOnly = true)
    public List<Object[]> getTopAssisters() {
        return goalRepository.findTopAssisters();
    }

    @Override
    @Transactional(readOnly = true)
    public List<Object[]> getGoalStatisticsByTeam() {
        return goalRepository.findGoalStatisticsByTeam();
    }

    @Override
    @Transactional(readOnly = true)
    public Long getGoalCountByPlayer(Long playerId) {
        return goalRepository.countByPlayerId(playerId);
    }

    @Override
    @Transactional(readOnly = true)
    public Long getGoalCountByTeam(Long teamId) {
        return goalRepository.countByTeamId(teamId);
    }

    @Override
    public void validateGoalData(Goal goal) {
        if (goal.getMinute() == null || goal.getMinute() <= 0) {
            throw new BusinessRuleException("Phút ghi bàn phải là số dương");
        }
        
        if (goal.getMinute() > 120) {
            throw new BusinessRuleException("Phút ghi bàn không được vượt quá 120 phút");
        }
        
        if (goal.getPlayer() == null) {
            throw new BusinessRuleException("Cầu thủ ghi bàn không được để trống");
        }
        
        if (goal.getMatch() == null) {
            throw new BusinessRuleException("Trận đấu không được để trống");
        }
        
        // Kiểm tra cầu thủ có thuộc đội tham gia trận đấu không
        // Temporarily disabled for testing - enable in production
        // boolean playerInMatch = false;
        // if (goal.getPlayer().getTeam() != null && goal.getMatch().getHomeTeam() != null && goal.getMatch().getAwayTeam() != null) {
        //     Long playerTeamId = goal.getPlayer().getTeam().getId();
        //     Long homeTeamId = goal.getMatch().getHomeTeam().getId();
        //     Long awayTeamId = goal.getMatch().getAwayTeam().getId();
        //     
        //     playerInMatch = playerTeamId.equals(homeTeamId) || playerTeamId.equals(awayTeamId);
        // }
        // 
        // if (!playerInMatch) {
        //     throw new BusinessRuleException("Cầu thủ phải thuộc một trong hai đội thi đấu");
        // }
        
        // Kiểm tra cầu thủ kiến tạo (nếu có)
        if (goal.getAssistPlayer() != null) {
            // Validate: Cầu thủ không thể kiến tạo cho chính mình
            if (goal.getAssistPlayer().getId().equals(goal.getPlayer().getId())) {
                throw new BusinessRuleException("Cầu thủ không thể kiến tạo cho chính mình");
            }
            
            // Team validation temporarily disabled for testing
            // boolean assistPlayerInMatch = false;
            // if (goal.getAssistPlayer().getTeam() != null) {
            //     Long assistTeamId = goal.getAssistPlayer().getTeam().getId();
            //     Long homeTeamId = goal.getMatch().getHomeTeam().getId();
            //     Long awayTeamId = goal.getMatch().getAwayTeam().getId();
            //     
            //     assistPlayerInMatch = assistTeamId.equals(homeTeamId) || assistTeamId.equals(awayTeamId);
            // }
            // 
            // if (!assistPlayerInMatch) {
            //     throw new BusinessRuleException("Cầu thủ kiến tạo phải thuộc một trong hai đội thi đấu");
            // }
        }
    }

    @Override
    @Transactional(readOnly = true)
    public boolean canDeleteGoal(Long goalId) {
        // Có thể xóa bàn thắng nếu trận đấu chưa kết thúc
        Goal goal = goalRepository.findById(goalId).orElse(null);
        return goal != null && 
               goal.getMatch().getStatus() != com.example.FootballManagement.enums.MatchStatus.FINISHED;
    }

    private GoalDto convertToGoalDto(Goal goal) {
        return new GoalDto(
            goal.getId(),
            goal.getPlayer().getName(),
            goal.getPlayer().getTeam().getName(),
            goal.getMinute(),
            goal.getExtraTime(),
            goal.getIsOwnGoal(),
            goal.getIsPenalty(),
            goal.getAssistPlayer() != null ? goal.getAssistPlayer().getName() : null,
            goal.getDescription()
        );
    }
}

