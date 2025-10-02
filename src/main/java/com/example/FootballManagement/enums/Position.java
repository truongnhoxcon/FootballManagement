package com.example.FootballManagement.enums;

public enum Position {
    GOALKEEPER("Thủ môn"),
    DEFENDER("Hậu vệ"),
    MIDFIELDER("Tiền vệ"),
    FORWARD("Tiền đạo");

    private final String vietnameseName;

    Position(String vietnameseName) {
        this.vietnameseName = vietnameseName;
    }

    public String getVietnameseName() {
        return vietnameseName;
    }
}


