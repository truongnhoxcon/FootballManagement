package com.example.FootballManagement.repository;

import com.example.FootballManagement.entity.GroupStage;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface GroupStageRepository extends JpaRepository<GroupStage, Long> {
    Optional<GroupStage> findByNameIgnoreCase(String name);
}


