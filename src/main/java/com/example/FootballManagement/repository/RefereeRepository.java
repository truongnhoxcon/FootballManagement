package com.example.FootballManagement.repository;

import com.example.FootballManagement.entity.Referee;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface RefereeRepository extends JpaRepository<Referee, Long> {
    
    // Tìm trọng tài theo tên
    List<Referee> findByNameContainingIgnoreCase(String name);
    
    // Tìm trọng tài theo quốc tịch
    List<Referee> findByNationalityIgnoreCase(String nationality);
    
    // Tìm trọng tài theo cấp bằng
    List<Referee> findByLicenseLevelIgnoreCase(String licenseLevel);
    
    // Tìm trọng tài theo khoảng tuổi
    List<Referee> findByBirthDateBetween(LocalDate startDate, LocalDate endDate);
    
    // Tìm trọng tài có kinh nghiệm lớn hơn hoặc bằng
    List<Referee> findByExperienceGreaterThanEqual(Integer experience);
    
    // Đếm số trận đấu đã điều khiển
    @Query("SELECT COUNT(m) FROM Match m WHERE m.referee.id = :refereeId")
    Long countMatchesByRefereeId(@Param("refereeId") Long refereeId);
    
    // Tìm trọng tài có nhiều trận đấu nhất
    @Query("SELECT r FROM Referee r LEFT JOIN r.matches m GROUP BY r ORDER BY COUNT(m) DESC")
    List<Referee> findRefereesWithMostMatches();
    
    // Tìm trọng tài theo thứ tự kinh nghiệm giảm dần
    List<Referee> findAllByOrderByExperienceDesc();
    
    // Tìm trọng tài chưa điều khiển trận nào
    @Query("SELECT r FROM Referee r WHERE r.matches IS EMPTY")
    List<Referee> findRefereesWithoutMatches();
}


