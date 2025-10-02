package com.example.FootballManagement.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "goals")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Goal {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotNull(message = "Phút ghi bàn không được để trống")
    @Positive(message = "Phút ghi bàn phải lớn hơn 0")
    @Column(nullable = false)
    private Integer minute;

    @Column
    private Integer extraTime; // Phút bù giờ (nếu có)

    @Column
    private Boolean isOwnGoal = false; // Có phải bàn thắng phản lưới nhà không

    @Column
    private Boolean isPenalty = false; // Có phải bàn thắng từ penalty không

    @Column(length = 500)
    private String description; // Mô tả bàn thắng

    // Mối quan hệ với cầu thủ ghi bàn
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "player_id")
    @NotNull(message = "Cầu thủ ghi bàn không được để trống")
    private Player player;

    // Mối quan hệ với trận đấu
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "match_id")
    @NotNull(message = "Trận đấu không được để trống")
    private Match match;

    // Cầu thủ kiến tạo (có thể null)
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "assist_player_id")
    private Player assistPlayer;
}


