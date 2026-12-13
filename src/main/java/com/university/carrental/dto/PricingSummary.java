package com.university.carrental.dto;

import java.math.BigDecimal;
import java.util.List;

public record PricingSummary(
        int rentalDays,
        BigDecimal dailyRate,
        BigDecimal baseRentalCost,
        BigDecimal addonsCost,
        BigDecimal totalRentalCost,
        BigDecimal depositAmount,
        List<String> appliedAddons
) {
}