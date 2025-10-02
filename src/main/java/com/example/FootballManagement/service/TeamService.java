package com.example.FootballManagement.service;

import com.example.FootballManagement.dto.TeamStandingDto;
import com.example.FootballManagement.entity.Team;

import java.util.List;
import java.util.Optional;

public interface TeamService {
    
    // CRUD operations
    Team createTeam(Team team);
    Team updateTeam(Long id, Team team);
    void deleteTeam(Long id);
    Optional<Team> getTeamById(Long id);
    List<Team> getAllTeams();
    
    // Business operations
    Optional<Team> getTeamByName(String name);
    List<Team> searchTeamsByName(String name);
    List<Team> getTeamsByStadium(Long stadiumId);
    Optional<Team> getTeamByCoach(Long coachId);
    
    // Statistics and calculations
    List<TeamStandingDto> getLeagueStandings();
    TeamStandingDto getTeamStanding(Long teamId);
    Long getTeamPoints(Long teamId);
    Long getTeamPlayerCount(Long teamId);
    
    // Validation
    boolean isTeamNameExists(String name);
    boolean canDeleteTeam(Long teamId);
    void validateTeamData(Team team);
}


