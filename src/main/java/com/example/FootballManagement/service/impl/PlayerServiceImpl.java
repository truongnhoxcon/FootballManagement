package com.example.FootballManagement.service.impl;

import com.example.FootballManagement.dto.PlayerStatisticsDto;
import com.example.FootballManagement.entity.Player;
import com.example.FootballManagement.enums.Position;
import com.example.FootballManagement.exception.BusinessRuleException;
import com.example.FootballManagement.exception.DuplicateResourceException;
import com.example.FootballManagement.exception.ResourceNotFoundException;
import com.example.FootballManagement.repository.CardRepository;
import com.example.FootballManagement.repository.GoalRepository;
import com.example.FootballManagement.repository.PlayerRepository;
import com.example.FootballManagement.service.PlayerService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.Period;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
public class PlayerServiceImpl implements PlayerService {

    private final PlayerRepository playerRepository;
    private final GoalRepository goalRepository;
    private final CardRepository cardRepository;

    @Override
    public Player createPlayer(Player player) {
        validatePlayerData(player);
        
        if (!isJerseyNumberAvailable(player.getJerseyNumber(), player.getTeam().getId())) {
            throw new DuplicateResourceException("Số áo " + player.getJerseyNumber() + " đã được sử dụng trong đội");
        }
        
        return playerRepository.save(player);
    }

    @Override
    public Player updatePlayer(Long id, Player player) {
        Player existingPlayer = playerRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Cầu thủ", "id", id));
        
        validatePlayerData(player);
        
        // Kiểm tra số áo nếu thay đổi
        if (!existingPlayer.getJerseyNumber().equals(player.getJerseyNumber()) ||
            !existingPlayer.getTeam().getId().equals(player.getTeam().getId())) {
            if (!isJerseyNumberAvailable(player.getJerseyNumber(), player.getTeam().getId())) {
                throw new DuplicateResourceException("Số áo " + player.getJerseyNumber() + " đã được sử dụng trong đội");
            }
        }
        
        existingPlayer.setName(player.getName());
        existingPlayer.setJerseyNumber(player.getJerseyNumber());
        existingPlayer.setPosition(player.getPosition());
        existingPlayer.setBirthDate(player.getBirthDate());
        existingPlayer.setNationality(player.getNationality());
        existingPlayer.setHeight(player.getHeight());
        existingPlayer.setWeight(player.getWeight());
        existingPlayer.setBiography(player.getBiography());
        existingPlayer.setTeam(player.getTeam());
        
        return playerRepository.save(existingPlayer);
    }

    @Override
    public void deletePlayer(Long id) {
        Player player = playerRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Cầu thủ", "id", id));
        
        if (!canDeletePlayer(id)) {
            throw new BusinessRuleException("Không thể xóa cầu thủ đã tham gia trận đấu");
        }
        
        playerRepository.delete(player);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Player> getPlayerById(Long id) {
        return playerRepository.findById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Player> getAllPlayers() {
        return playerRepository.findAll();
    }

    @Override
    @Transactional(readOnly = true)
    public List<Player> searchPlayersByName(String name) {
        return playerRepository.findByNameContainingIgnoreCase(name);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Player> getPlayersByTeam(Long teamId) {
        return playerRepository.findByTeamIdOrderByPosition(teamId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Player> getPlayersByPosition(Position position) {
        return playerRepository.findByPosition(position);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Player> getPlayersByTeamAndPosition(Long teamId, Position position) {
        return playerRepository.findByTeamIdAndPosition(teamId, position);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Player> getPlayerByJerseyNumberAndTeam(Integer jerseyNumber, Long teamId) {
        return playerRepository.findByJerseyNumberAndTeamId(jerseyNumber, teamId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Player> getPlayersByNationality(String nationality) {
        return playerRepository.findByNationalityIgnoreCase(nationality);
    }

    @Override
    @Transactional(readOnly = true)
    public List<PlayerStatisticsDto> getPlayerStatistics() {
        List<Player> players = playerRepository.findAll();
        return players.stream()
            .map(this::createPlayerStatisticsDto)
            .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public PlayerStatisticsDto getPlayerStatistics(Long playerId) {
        Player player = playerRepository.findById(playerId)
            .orElseThrow(() -> new ResourceNotFoundException("Cầu thủ", "id", playerId));
        
        return createPlayerStatisticsDto(player);
    }

    @Override
    @Transactional(readOnly = true)
    public List<PlayerStatisticsDto> getTopScorers(int limit) {
        List<Player> topScorers = playerRepository.findTopScorers();
        return topScorers.stream()
            .limit(limit)
            .map(this::createPlayerStatisticsDto)
            .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<PlayerStatisticsDto> getPlayersWithMostCards(int limit) {
        List<Player> playersWithMostCards = playerRepository.findPlayersWithMostCards();
        return playersWithMostCards.stream()
            .limit(limit)
            .map(this::createPlayerStatisticsDto)
            .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public Long getPlayerGoalCount(Long playerId) {
        return goalRepository.countByPlayerId(playerId);
    }

    @Override
    @Transactional(readOnly = true)
    public Long getPlayerCardCount(Long playerId) {
        return cardRepository.countByPlayerId(playerId);
    }

    @Override
    @Transactional(readOnly = true)
    public boolean isJerseyNumberAvailable(Integer jerseyNumber, Long teamId) {
        return !playerRepository.existsByJerseyNumberAndTeamId(jerseyNumber, teamId);
    }

    @Override
    public void validatePlayerData(Player player) {
        if (player.getName() == null || player.getName().trim().isEmpty()) {
            throw new BusinessRuleException("Tên cầu thủ không được để trống");
        }
        
        if (player.getJerseyNumber() == null || player.getJerseyNumber() <= 0) {
            throw new BusinessRuleException("Số áo phải là số dương");
        }
        
        if (player.getJerseyNumber() > 99) {
            throw new BusinessRuleException("Số áo không được vượt quá 99");
        }
        
        if (player.getPosition() == null) {
            throw new BusinessRuleException("Vị trí cầu thủ không được để trống");
        }
        
        if (player.getBirthDate() == null) {
            throw new BusinessRuleException("Ngày sinh không được để trống");
        }
        
        // Kiểm tra tuổi (phải từ 16 tuổi trở lên)
        int age = Period.between(player.getBirthDate(), LocalDate.now()).getYears();
        if (age < 16) {
            throw new BusinessRuleException("Cầu thủ phải từ 16 tuổi trở lên");
        }
        
        if (player.getTeam() == null) {
            throw new BusinessRuleException("Đội bóng không được để trống");
        }
    }

    @Override
    @Transactional(readOnly = true)
    public boolean canDeletePlayer(Long playerId) {
        Long goalCount = goalRepository.countByPlayerId(playerId);
        Long cardCount = cardRepository.countByPlayerId(playerId);
        return goalCount == 0 && cardCount == 0;
    }

    private PlayerStatisticsDto createPlayerStatisticsDto(Player player) {
        Long goals = goalRepository.countByPlayerId(player.getId());
        Long assists = 0L; // TODO: Implement assist counting
        Long yellowCards = cardRepository.countByPlayerIdAndCardType(player.getId(), 
            com.example.FootballManagement.enums.CardType.YELLOW);
        Long redCards = cardRepository.countByPlayerIdAndCardType(player.getId(), 
            com.example.FootballManagement.enums.CardType.RED);
        
        return new PlayerStatisticsDto(
            player.getId(),
            player.getName(),
            player.getTeam().getName(),
            player.getPosition(),
            player.getJerseyNumber(),
            goals.intValue(),
            assists.intValue(),
            yellowCards.intValue(),
            redCards.intValue(),
            0 // TODO: Implement matches played counting
        );
    }
}
