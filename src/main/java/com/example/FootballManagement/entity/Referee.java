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
@Table(name = "referees")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Referee {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Tên trọng tài không được để trống")
    @Column(nullable = false)
    private String name;

    @NotNull(message = "Ngày sinh không được để trống")
    @Column(nullable = false)
    private LocalDate birthDate;

    @Column
    private String nationality;

    @Column
    private Integer experience; // Số năm kinh nghiệm

    @Column
    private String licenseLevel; // Cấp bằng trọng tài

    // Một trọng tài có thể điều khiển nhiều trận đấu
    @OneToMany(mappedBy = "referee", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @JsonIgnore
    private List<Match> matches;
}


