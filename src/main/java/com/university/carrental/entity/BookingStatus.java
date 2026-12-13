package com.university.carrental.entity;

import java.util.List;

public enum BookingStatus {
    PENDING,
    CONFIRMED,
    ACTIVE,
    CANCELLED,
    COMPLETED;

    public static List<BookingStatus> activeBlockingStatuses() {
        return List.of(PENDING, CONFIRMED, ACTIVE);
    }
}