package com.example.FootballManagement.repository;

import com.example.FootballManagement.entity.GroupMatch;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface GroupMatchRepository extends JpaRepository<GroupMatch, Long> {
    List<GroupMatch> findByGroupStage_Id(Long groupStageId);
}


