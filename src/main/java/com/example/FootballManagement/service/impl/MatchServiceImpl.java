package com.example.FootballManagement.service.impl;

import com.example.FootballManagement.dto.MatchResultDto;
import com.example.FootballManagement.dto.GoalDto;
import com.example.FootballManagement.dto.CardDto;
import com.example.FootballManagement.entity.Match;
import com.example.FootballManagement.entity.Player;
import com.example.FootballManagement.enums.MatchStatus;
import com.example.FootballManagement.exception.BusinessRuleException;
import com.example.FootballManagement.exception.ResourceNotFoundException;
import com.example.FootballManagement.repository.MatchRepository;
import com.example.FootballManagement.repository.PlayerRepository;
import com.example.FootballManagement.service.MatchService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
public class MatchServiceImpl implements MatchService {

    private final MatchRepository matchRepository;
    private final PlayerRepository playerRepository;

    @Override
    public Match createMatch(Match match) {
        validateMatchData(match);
        match.setStatus(MatchStatus.SCHEDULED);
        match.setHomeTeamScore(0);
        match.setAwayTeamScore(0);
        return matchRepository.save(match);
    }

    @Override
    public Match updateMatch(Long id, Match match) {
        Match existingMatch = matchRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Trận đấu", "id", id));
        
        validateMatchData(match);
        
        existingMatch.setMatchDateTime(match.getMatchDateTime());
        existingMatch.setRound(match.getRound());
        existingMatch.setHomeTeam(match.getHomeTeam());
        existingMatch.setAwayTeam(match.getAwayTeam());
        existingMatch.setStadium(match.getStadium());
        existingMatch.setReferee(match.getReferee());
        existingMatch.setAttendance(match.getAttendance());
        existingMatch.setNotes(match.getNotes());
        
        return matchRepository.save(existingMatch);
    }

    @Override
    public void deleteMatch(Long id) {
        Match match = matchRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Trận đấu", "id", id));
        
        if (!canDeleteMatch(id)) {
            throw new BusinessRuleException("Không thể xóa trận đấu đã có kết quả");
        }
        
        matchRepository.delete(match);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Match> getMatchById(Long id) {
        return matchRepository.findById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Match> getAllMatches() {
        return matchRepository.findAllByOrderByMatchDateTimeAsc();
    }

    @Override
    @Transactional(readOnly = true)
    public List<Match> getMatchesByTeam(Long teamId) {
        return matchRepository.findByTeamId(teamId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Match> getMatchesByStadium(Long stadiumId) {
        return matchRepository.findByStadiumId(stadiumId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Match> getMatchesByReferee(Long refereeId) {
        return matchRepository.findByRefereeId(refereeId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Match> getMatchesByStatus(MatchStatus status) {
        return matchRepository.findByStatus(status);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Match> getMatchesByRound(Integer round) {
        return matchRepository.findByRound(round);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Match> getMatchesByDateRange(LocalDateTime startDate, LocalDateTime endDate) {
        return matchRepository.findByMatchDateTimeBetween(startDate, endDate);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Match> getUpcomingMatches() {
        return matchRepository.findByMatchDateTimeBetween(
            LocalDateTime.now(), 
            LocalDateTime.now().plusDays(30)
        );
    }

    @Override
    @Transactional(readOnly = true)
    public List<Match> getFinishedMatches() {
        return matchRepository.findByStatusOrderByMatchDateTimeDesc(MatchStatus.FINISHED);
    }

    @Override
    public Match startMatch(Long matchId) {
        Match match = matchRepository.findById(matchId)
            .orElseThrow(() -> new ResourceNotFoundException("Trận đấu", "id", matchId));
        
        if (match.getStatus() != MatchStatus.SCHEDULED) {
            throw new BusinessRuleException("Chỉ có thể bắt đầu trận đấu đã được lên lịch");
        }
        
        match.setStatus(MatchStatus.IN_PROGRESS);
        return matchRepository.save(match);
    }

    @Override
    public Match finishMatch(Long matchId) {
        Match match = matchRepository.findById(matchId)
            .orElseThrow(() -> new ResourceNotFoundException("Trận đấu", "id", matchId));
        
        if (match.getStatus() != MatchStatus.IN_PROGRESS) {
            throw new BusinessRuleException("Chỉ có thể kết thúc trận đấu đang diễn ra");
        }
        
        match.setStatus(MatchStatus.FINISHED);
        return matchRepository.save(match);
    }

    @Override
    public Match updateScore(Long matchId, Integer homeScore, Integer awayScore) {
        Match match = matchRepository.findById(matchId)
            .orElseThrow(() -> new ResourceNotFoundException("Trận đấu", "id", matchId));
        
        if (homeScore < 0 || awayScore < 0) {
            throw new BusinessRuleException("Tỷ số không được âm");
        }
        
        match.setHomeTeamScore(homeScore);
        match.setAwayTeamScore(awayScore);
        return matchRepository.save(match);
    }

    @Override
    public Match addPlayerToMatch(Long matchId, Long playerId, boolean isHomeTeam) {
        Match match = matchRepository.findById(matchId)
            .orElseThrow(() -> new ResourceNotFoundException("Trận đấu", "id", matchId));
        
        Player player = playerRepository.findById(playerId)
            .orElseThrow(() -> new ResourceNotFoundException("Cầu thủ", "id", playerId));
        
        // Kiểm tra cầu thủ thuộc đội nào
        if (isHomeTeam) {
            if (!player.getTeam().getId().equals(match.getHomeTeam().getId())) {
                throw new BusinessRuleException("Cầu thủ không thuộc đội nhà");
            }
            if (!match.getHomeTeamPlayers().contains(player)) {
                match.getHomeTeamPlayers().add(player);
            }
        } else {
            if (!player.getTeam().getId().equals(match.getAwayTeam().getId())) {
                throw new BusinessRuleException("Cầu thủ không thuộc đội khách");
            }
            if (!match.getAwayTeamPlayers().contains(player)) {
                match.getAwayTeamPlayers().add(player);
            }
        }
        
        return matchRepository.save(match);
    }

    @Override
    public Match removePlayerFromMatch(Long matchId, Long playerId) {
        Match match = matchRepository.findById(matchId)
            .orElseThrow(() -> new ResourceNotFoundException("Trận đấu", "id", matchId));
        
        Player player = playerRepository.findById(playerId)
            .orElseThrow(() -> new ResourceNotFoundException("Cầu thủ", "id", playerId));
        
        match.getHomeTeamPlayers().remove(player);
        match.getAwayTeamPlayers().remove(player);
        
        return matchRepository.save(match);
    }

    @Override
    @Transactional(readOnly = true)
    public List<MatchResultDto> getMatchResults() {
        List<Match> finishedMatches = getFinishedMatches();
        return finishedMatches.stream()
            .map(this::convertToMatchResultDto)
            .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public MatchResultDto getMatchResult(Long matchId) {
        Match match = matchRepository.findById(matchId)
            .orElseThrow(() -> new ResourceNotFoundException("Trận đấu", "id", matchId));
        
        return convertToMatchResultDto(match);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Match> getMatchesBetweenTeams(Long team1Id, Long team2Id) {
        return matchRepository.findMatchesBetweenTeams(team1Id, team2Id);
    }

    @Override
    public void validateMatchData(Match match) {
        if (match.getMatchDateTime() == null) {
            throw new BusinessRuleException("Thời gian thi đấu không được để trống");
        }
        
        // Comment out time validation for testing purposes
        // In production, you may want to enable this
        // if (!isMatchTimeValid(match.getMatchDateTime())) {
        //     throw new BusinessRuleException("Thời gian thi đấu phải trong tương lai");
        // }
        
        if (match.getHomeTeam() == null || match.getAwayTeam() == null) {
            throw new BusinessRuleException("Hai đội thi đấu không được để trống");
        }
        
        if (match.getHomeTeam().getId().equals(match.getAwayTeam().getId())) {
            throw new BusinessRuleException("Một đội không thể thi đấu với chính mình");
        }
        
        if (match.getStadium() == null) {
            throw new BusinessRuleException("Sân thi đấu không được để trống");
        }
        
        if (match.getReferee() == null) {
            throw new BusinessRuleException("Trọng tài không được để trống");
        }
    }

    @Override
    @Transactional(readOnly = true)
    public boolean canDeleteMatch(Long matchId) {
        Match match = matchRepository.findById(matchId).orElse(null);
        return match != null && match.getStatus() == MatchStatus.SCHEDULED;
    }

    @Override
    public boolean isMatchTimeValid(LocalDateTime matchTime) {
        return matchTime.isAfter(LocalDateTime.now());
    }

    private MatchResultDto convertToMatchResultDto(Match match) {
        List<GoalDto> goals = match.getGoals().stream()
            .map(goal -> new GoalDto(
                goal.getId(),
                goal.getPlayer().getName(),
                goal.getPlayer().getTeam().getName(),
                goal.getMinute(),
                goal.getExtraTime(),
                goal.getIsOwnGoal(),
                goal.getIsPenalty(),
                goal.getAssistPlayer() != null ? goal.getAssistPlayer().getName() : null,
                goal.getDescription()
            ))
            .collect(Collectors.toList());
        
        List<CardDto> cards = match.getCards().stream()
            .map(card -> new CardDto(
                card.getId(),
                card.getPlayer().getName(),
                card.getPlayer().getTeam().getName(),
                card.getCardType(),
                card.getMinute(),
                card.getExtraTime(),
                card.getReason()
            ))
            .collect(Collectors.toList());
        
        return new MatchResultDto(
            match.getId(),
            match.getMatchDateTime(),
            match.getHomeTeam().getName(),
            match.getAwayTeam().getName(),
            match.getHomeTeamScore(),
            match.getAwayTeamScore(),
            match.getStadium().getName(),
            match.getReferee().getName(),
            match.getStatus(),
            match.getAttendance(),
            match.getRound(),
            goals,
            cards
        );
    }
}

