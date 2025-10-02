package com.example.FootballManagement.controller;

import com.example.FootballManagement.dto.ApiResponse;
import com.example.FootballManagement.dto.CardDto;
import com.example.FootballManagement.entity.Card;
import com.example.FootballManagement.enums.CardType;
import com.example.FootballManagement.service.CardService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/cards")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class CardController {

    private final CardService cardService;

    @GetMapping
    public ResponseEntity<ApiResponse<List<Card>>> getAllCards() {
        List<Card> cards = cardService.getAllCards();
        return ResponseEntity.ok(ApiResponse.success("Lấy danh sách thẻ phạt thành công", cards));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<Card>> getCardById(@PathVariable Long id) {
        Card card = cardService.getCardById(id)
            .orElseThrow(() -> new com.example.FootballManagement.exception.ResourceNotFoundException("Thẻ phạt", "id", id));
        return ResponseEntity.ok(ApiResponse.success("Lấy thông tin thẻ phạt thành công", card));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<Card>> createCard(@Valid @RequestBody Card card) {
        Card createdCard = cardService.createCard(card);
        return ResponseEntity.status(HttpStatus.CREATED)
            .body(ApiResponse.success("Tạo thẻ phạt thành công", createdCard));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<Card>> updateCard(@PathVariable Long id, @Valid @RequestBody Card card) {
        Card updatedCard = cardService.updateCard(id, card);
        return ResponseEntity.ok(ApiResponse.success("Cập nhật thẻ phạt thành công", updatedCard));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteCard(@PathVariable Long id) {
        cardService.deleteCard(id);
        return ResponseEntity.ok(ApiResponse.success("Xóa thẻ phạt thành công", null));
    }

    @GetMapping("/by-player/{playerId}")
    public ResponseEntity<ApiResponse<List<Card>>> getCardsByPlayer(@PathVariable Long playerId) {
        List<Card> cards = cardService.getCardsByPlayer(playerId);
        return ResponseEntity.ok(ApiResponse.success("Lấy danh sách thẻ phạt theo cầu thủ thành công", cards));
    }

    @GetMapping("/by-match/{matchId}")
    public ResponseEntity<ApiResponse<List<Card>>> getCardsByMatch(@PathVariable Long matchId) {
        List<Card> cards = cardService.getCardsByMatch(matchId);
        return ResponseEntity.ok(ApiResponse.success("Lấy danh sách thẻ phạt theo trận đấu thành công", cards));
    }

    @GetMapping("/by-team/{teamId}")
    public ResponseEntity<ApiResponse<List<Card>>> getCardsByTeam(@PathVariable Long teamId) {
        List<Card> cards = cardService.getCardsByTeam(teamId);
        return ResponseEntity.ok(ApiResponse.success("Lấy danh sách thẻ phạt theo đội thành công", cards));
    }

    @GetMapping("/by-type/{cardType}")
    public ResponseEntity<ApiResponse<List<Card>>> getCardsByType(@PathVariable CardType cardType) {
        List<Card> cards = cardService.getCardsByType(cardType);
        return ResponseEntity.ok(ApiResponse.success("Lấy danh sách thẻ phạt theo loại thành công", cards));
    }

    @GetMapping("/yellow")
    public ResponseEntity<ApiResponse<List<Card>>> getYellowCards() {
        List<Card> cards = cardService.getYellowCards();
        return ResponseEntity.ok(ApiResponse.success("Lấy danh sách thẻ vàng thành công", cards));
    }

    @GetMapping("/red")
    public ResponseEntity<ApiResponse<List<Card>>> getRedCards() {
        List<Card> cards = cardService.getRedCards();
        return ResponseEntity.ok(ApiResponse.success("Lấy danh sách thẻ đỏ thành công", cards));
    }

    @GetMapping("/statistics")
    public ResponseEntity<ApiResponse<List<CardDto>>> getCardStatistics() {
        List<CardDto> statistics = cardService.getCardStatistics();
        return ResponseEntity.ok(ApiResponse.success("Lấy thống kê thẻ phạt thành công", statistics));
    }

    @GetMapping("/most-cards")
    public ResponseEntity<ApiResponse<List<Object[]>>> getPlayersWithMostCards() {
        List<Object[]> playersWithMostCards = cardService.getPlayersWithMostCards();
        return ResponseEntity.ok(ApiResponse.success("Lấy danh sách cầu thủ nhiều thẻ nhất thành công", playersWithMostCards));
    }

    @GetMapping("/statistics-by-team")
    public ResponseEntity<ApiResponse<List<Object[]>>> getCardStatisticsByTeam() {
        List<Object[]> statistics = cardService.getCardStatisticsByTeam();
        return ResponseEntity.ok(ApiResponse.success("Lấy thống kê thẻ phạt theo đội thành công", statistics));
    }

    @GetMapping("/count/player/{playerId}")
    public ResponseEntity<ApiResponse<Long>> getCardCountByPlayer(@PathVariable Long playerId) {
        Long count = cardService.getCardCountByPlayer(playerId);
        return ResponseEntity.ok(ApiResponse.success("Lấy số thẻ phạt của cầu thủ thành công", count));
    }

    @GetMapping("/count/team/{teamId}")
    public ResponseEntity<ApiResponse<Long>> getCardCountByTeam(@PathVariable Long teamId) {
        Long count = cardService.getCardCountByTeam(teamId);
        return ResponseEntity.ok(ApiResponse.success("Lấy số thẻ phạt của đội thành công", count));
    }

    @GetMapping("/count/player/{playerId}/type/{cardType}")
    public ResponseEntity<ApiResponse<Long>> getCardCountByPlayerAndType(
            @PathVariable Long playerId, @PathVariable CardType cardType) {
        Long count = cardService.getCardCountByPlayerAndType(playerId, cardType);
        return ResponseEntity.ok(ApiResponse.success("Lấy số thẻ phạt theo loại của cầu thủ thành công", count));
    }

    @GetMapping("/count/team/{teamId}/type/{cardType}")
    public ResponseEntity<ApiResponse<Long>> getCardCountByTeamAndType(
            @PathVariable Long teamId, @PathVariable CardType cardType) {
        Long count = cardService.getCardCountByTeamIdAndCardType(teamId, cardType);
        return ResponseEntity.ok(ApiResponse.success("Lấy số thẻ phạt theo loại của đội thành công", count));
    }
}


