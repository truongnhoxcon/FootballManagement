package com.example.FootballManagement.entity;

import com.example.FootballManagement.enums.CardType;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "cards")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Card {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotNull(message = "Loại thẻ không được để trống")
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private CardType cardType;

    @NotNull(message = "Phút nhận thẻ không được để trống")
    @Positive(message = "Phút nhận thẻ phải lớn hơn 0")
    @Column(nullable = false)
    private Integer minute;

    @Column
    private Integer extraTime; // Phút bù giờ (nếu có)

    @Column(length = 500)
    private String reason; // Lý do nhận thẻ

    // Mối quan hệ với cầu thủ nhận thẻ
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "player_id")
    @NotNull(message = "Cầu thủ nhận thẻ không được để trống")
    private Player player;

    // Mối quan hệ với trận đấu
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "match_id")
    @NotNull(message = "Trận đấu không được để trống")
    private Match match;
}


