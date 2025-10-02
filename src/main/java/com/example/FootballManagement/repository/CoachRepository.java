package com.example.FootballManagement.repository;

import com.example.FootballManagement.entity.Coach;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface CoachRepository extends JpaRepository<Coach, Long> {
    
    // Tìm huấn luyện viên theo tên
    List<Coach> findByNameContainingIgnoreCase(String name);
    
    // Tìm huấn luyện viên theo quốc tịch
    List<Coach> findByNationalityIgnoreCase(String nationality);
    
    // Tìm huấn luyện viên theo khoảng tuổi
    List<Coach> findByBirthDateBetween(LocalDate startDate, LocalDate endDate);
    
    // Tìm huấn luyện viên có kinh nghiệm lớn hơn hoặc bằng
    List<Coach> findByExperienceGreaterThanEqual(Integer experience);
    
    // Tìm huấn luyện viên chưa có đội
    @Query("SELECT c FROM Coach c WHERE c.team IS NULL")
    List<Coach> findAvailableCoaches();
    
    // Tìm huấn luyện viên đang dẫn dắt đội
    @Query("SELECT c FROM Coach c WHERE c.team IS NOT NULL")
    List<Coach> findCoachesWithTeam();
    
    // Kiểm tra huấn luyện viên có đang dẫn dắt đội nào không
    @Query("SELECT COUNT(c) > 0 FROM Coach c WHERE c.id = :coachId AND c.team IS NOT NULL")
    boolean isCoachCurrentlyCoaching(@Param("coachId") Long coachId);
}
