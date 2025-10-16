package com.example.FootballManagement.repository;

import com.example.FootballManagement.entity.GroupStage;
import com.example.FootballManagement.entity.GroupTeam;
import com.example.FootballManagement.entity.Team;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface GroupTeamRepository extends JpaRepository<GroupTeam, Long> {
    List<GroupTeam> findByGroupStage_Id(Long groupStageId);
    Optional<GroupTeam> findByGroupStageAndTeam(GroupStage groupStage, Team team);
}


