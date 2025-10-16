package com.example.FootballManagement.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "group_stages")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class GroupStage {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Tên bảng không được để trống")
    @Column(nullable = false, unique = true)
    private String name; // e.g., Bảng A
}


