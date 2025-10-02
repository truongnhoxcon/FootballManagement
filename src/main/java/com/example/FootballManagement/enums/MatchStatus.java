package com.example.FootballManagement.enums;

public enum MatchStatus {
    SCHEDULED("Đã lên lịch"),
    IN_PROGRESS("Đang diễn ra"),
    FINISHED("Đã kết thúc"),
    CANCELLED("Đã hủy");

    private final String vietnameseName;

    MatchStatus(String vietnameseName) {
        this.vietnameseName = vietnameseName;
    }

    public String getVietnameseName() {
        return vietnameseName;
    }
}


