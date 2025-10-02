package com.example.FootballManagement.enums;

public enum CardType {
    YELLOW("Thẻ vàng"),
    RED("Thẻ đỏ");

    private final String vietnameseName;

    CardType(String vietnameseName) {
        this.vietnameseName = vietnameseName;
    }

    public String getVietnameseName() {
        return vietnameseName;
    }
}


