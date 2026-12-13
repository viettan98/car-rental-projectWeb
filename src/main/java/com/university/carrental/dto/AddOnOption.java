package com.university.carrental.dto;

import java.math.BigDecimal;

public record AddOnOption(
        String code,
        String label,
        BigDecimal dailyFee
) {
}