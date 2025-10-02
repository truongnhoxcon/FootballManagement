package com.example.FootballManagement.repository;

import com.example.FootballManagement.entity.Stadium;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface StadiumRepository extends JpaRepository<Stadium, Long> {
    
    // Tìm sân theo tên
    Optional<Stadium> findByName(String name);
    
    // Tìm sân theo địa chỉ
    List<Stadium> findByAddressContainingIgnoreCase(String address);
    
    // Tìm sân có sức chứa lớn hơn hoặc bằng
    List<Stadium> findByCapacityGreaterThanEqual(Integer capacity);
    
    // Tìm sân có sức chứa trong khoảng
    List<Stadium> findByCapacityBetween(Integer minCapacity, Integer maxCapacity);
    
    // Kiểm tra sân có đang được sử dụng làm sân nhà không
    @Query("SELECT COUNT(t) > 0 FROM Team t WHERE t.homeStadium.id = :stadiumId")
    boolean isStadiumUsedAsHome(@Param("stadiumId") Long stadiumId);
    
    // Lấy danh sách sân theo thứ tự sức chứa giảm dần
    List<Stadium> findAllByOrderByCapacityDesc();
}


