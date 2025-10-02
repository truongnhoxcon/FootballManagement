package com.example.FootballManagement.repository;

import com.example.FootballManagement.entity.Match;
import com.example.FootballManagement.enums.MatchStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface MatchRepository extends JpaRepository<Match, Long> {
    
    // Tìm trận đấu theo đội nhà
    List<Match> findByHomeTeamId(Long homeTeamId);
    
    // Tìm trận đấu theo đội khách
    List<Match> findByAwayTeamId(Long awayTeamId);
    
    // Tìm tất cả trận đấu của một đội (cả nhà và khách)
    @Query("SELECT m FROM Match m WHERE m.homeTeam.id = :teamId OR m.awayTeam.id = :teamId")
    List<Match> findByTeamId(@Param("teamId") Long teamId);
    
    // Tìm trận đấu theo sân
    List<Match> findByStadiumId(Long stadiumId);
    
    // Tìm trận đấu theo trọng tài
    List<Match> findByRefereeId(Long refereeId);
    
    // Tìm trận đấu theo trạng thái
    List<Match> findByStatus(MatchStatus status);
    
    // Tìm trận đấu theo vòng đấu
    List<Match> findByRound(Integer round);
    
    // Tìm trận đấu trong khoảng thời gian
    List<Match> findByMatchDateTimeBetween(LocalDateTime startDate, LocalDateTime endDate);
    
    // Tìm trận đấu theo thứ tự thời gian
    List<Match> findAllByOrderByMatchDateTimeAsc();
    
    // Tìm trận đấu đã kết thúc
    List<Match> findByStatusOrderByMatchDateTimeDesc(MatchStatus status);
    
    // Tính tổng số bàn thắng trong một trận
    @Query("SELECT (m.homeTeamScore + m.awayTeamScore) FROM Match m WHERE m.id = :matchId")
    Integer getTotalGoalsInMatch(@Param("matchId") Long matchId);
    
    // Tìm trận đấu có nhiều bàn thắng nhất
    @Query("SELECT m FROM Match m WHERE m.status = 'FINISHED' ORDER BY (m.homeTeamScore + m.awayTeamScore) DESC")
    List<Match> findMatchesWithMostGoals();
    
    // Tìm trận đấu giữa 2 đội cụ thể
    @Query("SELECT m FROM Match m WHERE (m.homeTeam.id = :team1Id AND m.awayTeam.id = :team2Id) OR (m.homeTeam.id = :team2Id AND m.awayTeam.id = :team1Id)")
    List<Match> findMatchesBetweenTeams(@Param("team1Id") Long team1Id, @Param("team2Id") Long team2Id);
    
    // Thống kê trận thắng/thua/hòa của một đội
    @Query("SELECT " +
           "SUM(CASE WHEN (m.homeTeam.id = :teamId AND m.homeTeamScore > m.awayTeamScore) OR (m.awayTeam.id = :teamId AND m.awayTeamScore > m.homeTeamScore) THEN 1 ELSE 0 END) as wins, " +
           "SUM(CASE WHEN m.homeTeamScore = m.awayTeamScore THEN 1 ELSE 0 END) as draws, " +
           "SUM(CASE WHEN (m.homeTeam.id = :teamId AND m.homeTeamScore < m.awayTeamScore) OR (m.awayTeam.id = :teamId AND m.awayTeamScore < m.homeTeamScore) THEN 1 ELSE 0 END) as losses " +
           "FROM Match m WHERE (m.homeTeam.id = :teamId OR m.awayTeam.id = :teamId) AND m.status = 'FINISHED'")
    Object[] getTeamStatistics(@Param("teamId") Long teamId);
    
    // Tính tổng điểm của một đội
    @Query("SELECT " +
           "SUM(CASE WHEN (m.homeTeam.id = :teamId AND m.homeTeamScore > m.awayTeamScore) OR (m.awayTeam.id = :teamId AND m.awayTeamScore > m.homeTeamScore) THEN 3 " +
           "WHEN m.homeTeamScore = m.awayTeamScore THEN 1 ELSE 0 END) " +
           "FROM Match m WHERE (m.homeTeam.id = :teamId OR m.awayTeam.id = :teamId) AND m.status = 'FINISHED'")
    Long calculateTeamPoints(@Param("teamId") Long teamId);
}


