package com.example.FootballManagement.entity;

import com.example.FootballManagement.enums.MatchStatus;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(name = "matches")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Match {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotNull(message = "Thời gian thi đấu không được để trống")
    @Column(nullable = false)
    private LocalDateTime matchDateTime;

    @Column
    private Integer round; // Vòng đấu

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private MatchStatus status;

    @PositiveOrZero(message = "Số khán giả không được âm")
    @Column
    private Integer attendance; // Số khán giả

    @PositiveOrZero(message = "Tỷ số đội nhà không được âm")
    @Column
    private Integer homeTeamScore = 0;

    @PositiveOrZero(message = "Tỷ số đội khách không được âm")
    @Column
    private Integer awayTeamScore = 0;

    @Column(length = 1000)
    private String notes; // Ghi chú về trận đấu

    // Mối quan hệ với đội nhà
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "home_team_id")
    @NotNull(message = "Đội nhà không được để trống")
    private Team homeTeam;

    // Mối quan hệ với đội khách
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "away_team_id")
    @NotNull(message = "Đội khách không được để trống")
    private Team awayTeam;

    // Mối quan hệ với sân thi đấu
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "stadium_id")
    @NotNull(message = "Sân thi đấu không được để trống")
    private Stadium stadium;

    // Mối quan hệ với trọng tài
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "referee_id")
    @NotNull(message = "Trọng tài không được để trống")
    private Referee referee;

    // Danh sách cầu thủ ra sân của đội nhà
    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
        name = "match_home_team_players",
        joinColumns = @JoinColumn(name = "match_id"),
        inverseJoinColumns = @JoinColumn(name = "player_id")
    )
    @JsonIgnore
    private List<Player> homeTeamPlayers;

    // Danh sách cầu thủ ra sân của đội khách
    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
        name = "match_away_team_players",
        joinColumns = @JoinColumn(name = "match_id"),
        inverseJoinColumns = @JoinColumn(name = "player_id")
    )
    @JsonIgnore
    private List<Player> awayTeamPlayers;

    // Danh sách bàn thắng trong trận đấu
    @OneToMany(mappedBy = "match", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @JsonIgnore
    private List<Goal> goals;

    // Danh sách thẻ phạt trong trận đấu
    @OneToMany(mappedBy = "match", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @JsonIgnore
    private List<Card> cards;
}

