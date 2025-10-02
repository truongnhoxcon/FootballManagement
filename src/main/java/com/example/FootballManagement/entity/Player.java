package com.example.FootballManagement.entity;

import com.example.FootballManagement.enums.Position;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.List;

@Entity
@Table(name = "players")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Player {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Tên cầu thủ không được để trống")
    @Column(nullable = false)
    private String name;

    @NotNull(message = "Số áo không được để trống")
    @Positive(message = "Số áo phải lớn hơn 0")
    @Column(nullable = false)
    private Integer jerseyNumber;

    @NotNull(message = "Vị trí không được để trống")
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Position position;

    @NotNull(message = "Ngày sinh không được để trống")
    @Column(nullable = false)
    private LocalDate birthDate;

    @Column
    private String nationality;

    @Column
    private Double height; // Chiều cao (cm)

    @Column
    private Double weight; // Cân nặng (kg)

    @Column(length = 1000)
    private String biography;

    // Mối quan hệ với đội (một cầu thủ thuộc về một đội)
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "team_id")
    @NotNull(message = "Đội không được để trống")
    private Team team;

    // Một cầu thủ có thể ghi nhiều bàn thắng
    @OneToMany(mappedBy = "player", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @JsonIgnore
    private List<Goal> goals;

    // Một cầu thủ có thể nhận nhiều thẻ phạt
    @OneToMany(mappedBy = "player", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @JsonIgnore
    private List<Card> cards;

    // Một cầu thủ có thể tham gia nhiều trận đấu
    @ManyToMany(mappedBy = "homeTeamPlayers", fetch = FetchType.LAZY)
    @JsonIgnore
    private List<Match> homeMatches;

    @ManyToMany(mappedBy = "awayTeamPlayers", fetch = FetchType.LAZY)
    @JsonIgnore
    private List<Match> awayMatches;
}

