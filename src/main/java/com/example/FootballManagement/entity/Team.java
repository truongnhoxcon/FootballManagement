package com.example.FootballManagement.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.List;

@Entity
@Table(name = "teams")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Team {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Tên đội không được để trống")
    @Column(nullable = false, unique = true)
    private String name;

    @Column
    private LocalDate foundedDate;

    @Column
    private String logo; // URL hoặc path đến logo

    @Column(length = 1000)
    private String description;

    // Mối quan hệ với huấn luyện viên (một đội có một huấn luyện viên)
    @OneToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "coach_id")
    private Coach coach;

    // Mối quan hệ với sân nhà (một đội có một sân nhà)
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "home_stadium_id")
    @NotNull(message = "Sân nhà không được để trống")
    private Stadium homeStadium;

    // Một đội có nhiều cầu thủ
    @OneToMany(mappedBy = "team", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @JsonIgnore
    private List<Player> players;

    // Một đội tham gia nhiều trận đấu với vai trò đội nhà
    @OneToMany(mappedBy = "homeTeam", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @JsonIgnore
    private List<Match> homeMatches;

    // Một đội tham gia nhiều trận đấu với vai trò đội khách
    @OneToMany(mappedBy = "awayTeam", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @JsonIgnore
    private List<Match> awayMatches;
}

