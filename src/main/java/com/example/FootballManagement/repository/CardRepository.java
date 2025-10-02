package com.example.FootballManagement.repository;

import com.example.FootballManagement.entity.Card;
import com.example.FootballManagement.enums.CardType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CardRepository extends JpaRepository<Card, Long> {
    
    // Tìm thẻ phạt theo cầu thủ
    List<Card> findByPlayerId(Long playerId);
    
    // Tìm thẻ phạt theo trận đấu
    List<Card> findByMatchId(Long matchId);
    
    // Tìm thẻ phạt theo loại thẻ
    List<Card> findByCardType(CardType cardType);
    
    // Tìm thẻ phạt theo cầu thủ và loại thẻ
    List<Card> findByPlayerIdAndCardType(Long playerId, CardType cardType);
    
    // Tìm thẻ phạt theo trận đấu và sắp xếp theo thời gian
    List<Card> findByMatchIdOrderByMinuteAsc(Long matchId);
    
    // Đếm số thẻ của cầu thủ
    Long countByPlayerId(Long playerId);
    
    // Đếm số thẻ vàng của cầu thủ
    Long countByPlayerIdAndCardType(Long playerId, CardType cardType);
    
    // Đếm số thẻ trong trận đấu
    Long countByMatchId(Long matchId);
    
    // Top cầu thủ có nhiều thẻ nhất
    @Query("SELECT c.player, COUNT(c) as cardCount FROM Card c GROUP BY c.player ORDER BY COUNT(c) DESC")
    List<Object[]> findPlayersWithMostCards();
    
    // Top cầu thủ có nhiều thẻ vàng nhất
    @Query("SELECT c.player, COUNT(c) as yellowCardCount FROM Card c WHERE c.cardType = 'YELLOW' GROUP BY c.player ORDER BY COUNT(c) DESC")
    List<Object[]> findPlayersWithMostYellowCards();
    
    // Top cầu thủ có nhiều thẻ đỏ nhất
    @Query("SELECT c.player, COUNT(c) as redCardCount FROM Card c WHERE c.cardType = 'RED' GROUP BY c.player ORDER BY COUNT(c) DESC")
    List<Object[]> findPlayersWithMostRedCards();
    
    // Thống kê thẻ phạt theo đội
    @Query("SELECT c.player.team, COUNT(c) as cardCount FROM Card c GROUP BY c.player.team ORDER BY COUNT(c) DESC")
    List<Object[]> findCardStatisticsByTeam();
    
    // Thống kê thẻ vàng theo đội
    @Query("SELECT c.player.team, COUNT(c) as yellowCardCount FROM Card c WHERE c.cardType = 'YELLOW' GROUP BY c.player.team ORDER BY COUNT(c) DESC")
    List<Object[]> findYellowCardStatisticsByTeam();
    
    // Thống kê thẻ đỏ theo đội
    @Query("SELECT c.player.team, COUNT(c) as redCardCount FROM Card c WHERE c.cardType = 'RED' GROUP BY c.player.team ORDER BY COUNT(c) DESC")
    List<Object[]> findRedCardStatisticsByTeam();
    
    // Tìm thẻ phạt trong khoảng phút
    List<Card> findByMinuteBetween(Integer startMinute, Integer endMinute);
    
    // Tìm thẻ phạt của đội trong trận đấu cụ thể
    @Query("SELECT c FROM Card c WHERE c.match.id = :matchId AND c.player.team.id = :teamId ORDER BY c.minute ASC")
    List<Card> findByMatchIdAndTeamId(@Param("matchId") Long matchId, @Param("teamId") Long teamId);
    
    // Đếm tổng số thẻ của đội
    @Query("SELECT COUNT(c) FROM Card c WHERE c.player.team.id = :teamId")
    Long countByTeamId(@Param("teamId") Long teamId);
    
    // Đếm số thẻ theo loại của đội
    @Query("SELECT COUNT(c) FROM Card c WHERE c.player.team.id = :teamId AND c.cardType = :cardType")
    Long countByTeamIdAndCardType(@Param("teamId") Long teamId, @Param("cardType") CardType cardType);
}


