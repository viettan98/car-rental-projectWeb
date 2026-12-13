package com.university.carrental.service;

import com.university.carrental.dto.AddOnOption;
import com.university.carrental.dto.PricingSummary;
import com.university.carrental.entity.Car;
import com.university.carrental.exception.InvalidDateRangeException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Service;

@Service
public class PricingService {

    private static final Map<String, AddOnOption> CATALOG = new LinkedHashMap<>();

    static {
        CATALOG.put("GPS", new AddOnOption("GPS", "GPS Navigation", new BigDecimal("8.00")));
        CATALOG.put("CHILD_SEAT", new AddOnOption("CHILD_SEAT", "Child Safety Seat", new BigDecimal("10.00")));
        CATALOG.put("FULL_INSURANCE", new AddOnOption("FULL_INSURANCE", "Collision Protection", new BigDecimal("18.00")));
    }

    public List<AddOnOption> getAvailableAddOns() {
        return List.copyOf(CATALOG.values());
    }

    public void validateDateRange(LocalDateTime pickupDatetime, LocalDateTime returnDatetime) {
        if (pickupDatetime == null || returnDatetime == null) {
            throw new InvalidDateRangeException("Pickup and return date/time must be provided.");
        }
        if (!returnDatetime.isAfter(pickupDatetime)) {
            throw new InvalidDateRangeException("Return date/time must be after pickup date/time.");
        }
    }

    public int calculateRentalDays(LocalDateTime pickupDatetime, LocalDateTime returnDatetime) {
        validateDateRange(pickupDatetime, returnDatetime);
        long minutes = Duration.between(pickupDatetime, returnDatetime).toMinutes();
        long days = (minutes + (24L * 60L) - 1L) / (24L * 60L);
        return (int) Math.max(1L, days);
    }

    public PricingSummary calculatePricing(
            Car car,
            LocalDateTime pickupDatetime,
            LocalDateTime returnDatetime,
            List<String> selectedAddonCodes
    ) {
        int rentalDays = calculateRentalDays(pickupDatetime, returnDatetime);
        BigDecimal dailyRate = car.getDailyRate().setScale(2, RoundingMode.HALF_UP);
        BigDecimal baseRentalCost = dailyRate.multiply(BigDecimal.valueOf(rentalDays)).setScale(2, RoundingMode.HALF_UP);

        BigDecimal dailyAddonsTotal = BigDecimal.ZERO;
        List<String> appliedAddons = new ArrayList<>();
        if (selectedAddonCodes != null) {
            for (String code : selectedAddonCodes) {
                if (code == null) {
                    continue;
                }
                AddOnOption option = CATALOG.get(code.trim().toUpperCase());
                if (option != null && !appliedAddons.contains(option.code())) {
                    dailyAddonsTotal = dailyAddonsTotal.add(option.dailyFee());
                    appliedAddons.add(option.code());
                }
            }
        }

        BigDecimal addonsCost = dailyAddonsTotal.multiply(BigDecimal.valueOf(rentalDays)).setScale(2, RoundingMode.HALF_UP);
        BigDecimal totalRentalCost = baseRentalCost.add(addonsCost).setScale(2, RoundingMode.HALF_UP);
        BigDecimal depositAmount = car.getDepositAmount().setScale(2, RoundingMode.HALF_UP);

        return new PricingSummary(
                rentalDays,
                dailyRate,
                baseRentalCost,
                addonsCost,
                totalRentalCost,
                depositAmount,
                appliedAddons
        );
    }
}