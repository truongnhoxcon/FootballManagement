package com.example.FootballManagement.repository;

import com.example.FootballManagement.entity.Player;
import com.example.FootballManagement.enums.Position;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface PlayerRepository extends JpaRepository<Player, Long> {
    
    // Tìm cầu thủ theo tên
    List<Player> findByNameContainingIgnoreCase(String name);
    
    // Tìm cầu thủ theo đội
    List<Player> findByTeamId(Long teamId);
    
    // Tìm cầu thủ theo vị trí
    List<Player> findByPosition(Position position);
    
    // Tìm cầu thủ theo đội và vị trí
    List<Player> findByTeamIdAndPosition(Long teamId, Position position);
    
    // Tìm cầu thủ theo số áo và đội
    Optional<Player> findByJerseyNumberAndTeamId(Integer jerseyNumber, Long teamId);
    
    // Tìm cầu thủ theo quốc tịch
    List<Player> findByNationalityIgnoreCase(String nationality);
    
    // Tìm cầu thủ theo khoảng tuổi
    List<Player> findByBirthDateBetween(LocalDate startDate, LocalDate endDate);
    
    // Tìm cầu thủ theo khoảng chiều cao
    List<Player> findByHeightBetween(Double minHeight, Double maxHeight);
    
    // Đếm số bàn thắng của cầu thủ
    @Query("SELECT COUNT(g) FROM Goal g WHERE g.player.id = :playerId")
    Long countGoalsByPlayerId(@Param("playerId") Long playerId);
    
    // Đếm số thẻ của cầu thủ
    @Query("SELECT COUNT(c) FROM Card c WHERE c.player.id = :playerId")
    Long countCardsByPlayerId(@Param("playerId") Long playerId);
    
    // Top ghi bàn
    @Query("SELECT p FROM Player p LEFT JOIN p.goals g GROUP BY p ORDER BY COUNT(g) DESC")
    List<Player> findTopScorers();
    
    // Cầu thủ có nhiều thẻ nhất
    @Query("SELECT p FROM Player p LEFT JOIN p.cards c GROUP BY p ORDER BY COUNT(c) DESC")
    List<Player> findPlayersWithMostCards();
    
    // Kiểm tra số áo đã được sử dụng trong đội chưa
    boolean existsByJerseyNumberAndTeamId(Integer jerseyNumber, Long teamId);
    
    // Tìm cầu thủ theo đội và sắp xếp theo vị trí
    List<Player> findByTeamIdOrderByPosition(Long teamId);
}


