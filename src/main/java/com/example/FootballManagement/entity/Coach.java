package com.example.FootballManagement.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Entity
@Table(name = "coaches")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Coach {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Tên huấn luyện viên không được để trống")
    @Column(nullable = false)
    private String name;

    @NotNull(message = "Ngày sinh không được để trống")
    @Column(nullable = false)
    private LocalDate birthDate;

    @Column
    private String nationality;

    @Column
    private Integer experience; // Số năm kinh nghiệm

    @Column(length = 1000)
    private String biography;

    // Một huấn luyện viên chỉ dẫn dắt một đội tại một thời điểm
    @OneToOne(mappedBy = "coach", fetch = FetchType.LAZY)
    @JsonIgnore
    private Team team;
}

