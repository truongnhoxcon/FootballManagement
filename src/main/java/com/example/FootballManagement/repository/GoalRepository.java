package com.example.FootballManagement.repository;

import com.example.FootballManagement.entity.Goal;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface GoalRepository extends JpaRepository<Goal, Long> {
    
    // Tìm bàn thắng theo cầu thủ
    List<Goal> findByPlayerId(Long playerId);
    
    // Tìm bàn thắng theo trận đấu
    List<Goal> findByMatchId(Long matchId);
    
    // Tìm bàn thắng theo trận đấu và sắp xếp theo thời gian
    List<Goal> findByMatchIdOrderByMinuteAsc(Long matchId);
    
    // Tìm bàn thắng penalty
    List<Goal> findByIsPenaltyTrue();
    
    // Tìm bàn thắng phản lưới nhà
    List<Goal> findByIsOwnGoalTrue();
    
    // Tìm bàn thắng có kiến tạo
    List<Goal> findByAssistPlayerIsNotNull();
    
    // Đếm số bàn thắng của cầu thủ
    Long countByPlayerId(Long playerId);
    
    // Đếm số bàn thắng trong trận đấu
    Long countByMatchId(Long matchId);
    
    // Đếm số bàn thắng penalty của cầu thủ
    Long countByPlayerIdAndIsPenaltyTrue(Long playerId);
    
    // Top ghi bàn trong giải
    @Query("SELECT g.player, COUNT(g) as goalCount FROM Goal g GROUP BY g.player ORDER BY COUNT(g) DESC")
    List<Object[]> findTopScorers();
    
    // Top kiến tạo trong giải
    @Query("SELECT g.assistPlayer, COUNT(g) as assistCount FROM Goal g WHERE g.assistPlayer IS NOT NULL GROUP BY g.assistPlayer ORDER BY COUNT(g) DESC")
    List<Object[]> findTopAssisters();
    
    // Thống kê bàn thắng theo đội
    @Query("SELECT g.player.team, COUNT(g) as goalCount FROM Goal g GROUP BY g.player.team ORDER BY COUNT(g) DESC")
    List<Object[]> findGoalStatisticsByTeam();
    
    // Tìm bàn thắng trong khoảng phút
    List<Goal> findByMinuteBetween(Integer startMinute, Integer endMinute);
    
    // Tìm bàn thắng của đội trong trận đấu cụ thể
    @Query("SELECT g FROM Goal g WHERE g.match.id = :matchId AND g.player.team.id = :teamId ORDER BY g.minute ASC")
    List<Goal> findByMatchIdAndTeamId(@Param("matchId") Long matchId, @Param("teamId") Long teamId);
    
    // Đếm tổng số bàn thắng của đội
    @Query("SELECT COUNT(g) FROM Goal g WHERE g.player.team.id = :teamId")
    Long countByTeamId(@Param("teamId") Long teamId);
}


