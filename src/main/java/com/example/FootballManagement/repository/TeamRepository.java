package com.example.FootballManagement.repository;

import com.example.FootballManagement.entity.Team;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface TeamRepository extends JpaRepository<Team, Long> {
    
    // Tìm đội theo tên
    Optional<Team> findByName(String name);
    
    // Tìm đội theo tên (không phân biệt hoa thường)
    List<Team> findByNameContainingIgnoreCase(String name);
    
    // Tìm đội theo sân nhà
    List<Team> findByHomeStadiumId(Long stadiumId);
    
    // Tìm đội theo huấn luyện viên
    Optional<Team> findByCoachId(Long coachId);
    
    // Lấy tất cả đội theo thứ tự tên
    List<Team> findAllByOrderByNameAsc();
    
    // Đếm số cầu thủ của đội
    @Query("SELECT COUNT(p) FROM Player p WHERE p.team.id = :teamId")
    Long countPlayersByTeamId(@Param("teamId") Long teamId);
    
    // Tìm đội có số cầu thủ trong khoảng
    @Query("SELECT t FROM Team t WHERE (SELECT COUNT(p) FROM Player p WHERE p.team = t) BETWEEN :minPlayers AND :maxPlayers")
    List<Team> findTeamsByPlayerCountBetween(@Param("minPlayers") Long minPlayers, @Param("maxPlayers") Long maxPlayers);
    
    // Kiểm tra tên đội đã tồn tại chưa
    boolean existsByName(String name);
    
    // Tìm đội theo năm thành lập
    @Query("SELECT t FROM Team t WHERE YEAR(t.foundedDate) = :year")
    List<Team> findByFoundedYear(@Param("year") Integer year);
}


