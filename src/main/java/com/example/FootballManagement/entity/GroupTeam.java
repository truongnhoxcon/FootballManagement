package com.example.FootballManagement.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "group_teams", uniqueConstraints = @UniqueConstraint(columnNames = {"group_stage_id", "team_id"}))
@Data
@NoArgsConstructor
@AllArgsConstructor
public class GroupTeam {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "group_stage_id", nullable = false)
    @NotNull
    private GroupStage groupStage;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "team_id", nullable = false)
    @NotNull
    private Team team;

    @Column(nullable = false)
    private Integer points = 0;

    @Column(nullable = false)
    private Integer goalsFor = 0;

    @Column(nullable = false)
    private Integer goalsAgainst = 0;

    @Column(nullable = false)
    private Integer matchesPlayed = 0;
}


