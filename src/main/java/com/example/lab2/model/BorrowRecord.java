package com.example.lab2.model;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class BorrowRecord {
    private Long id;
    private String equipmentName;
    private String borrowerName;
    private String borrowPurpose;
    private LocalDateTime expectedBorrowTime;
    private LocalDateTime createdAt;

    private static final DateTimeFormatter DISPLAY_FORMAT =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getEquipmentName() {
        return equipmentName;
    }

    public void setEquipmentName(String equipmentName) {
        this.equipmentName = equipmentName;
    }

    public String getBorrowerName() {
        return borrowerName;
    }

    public void setBorrowerName(String borrowerName) {
        this.borrowerName = borrowerName;
    }

    public String getBorrowPurpose() {
        return borrowPurpose;
    }

    public void setBorrowPurpose(String borrowPurpose) {
        this.borrowPurpose = borrowPurpose;
    }

    public LocalDateTime getExpectedBorrowTime() {
        return expectedBorrowTime;
    }

    public void setExpectedBorrowTime(LocalDateTime expectedBorrowTime) {
        this.expectedBorrowTime = expectedBorrowTime;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public String getExpectedBorrowTimeText() {
        return expectedBorrowTime == null ? "" : expectedBorrowTime.format(DISPLAY_FORMAT);
    }

    public String getCreatedAtText() {
        return createdAt == null ? "" : createdAt.format(DISPLAY_FORMAT);
    }
}
