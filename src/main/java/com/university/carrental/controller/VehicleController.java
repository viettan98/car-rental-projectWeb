package com.university.carrental.controller;

import com.university.carrental.dto.BookingForm;
import com.university.carrental.dto.PricingSummary;
import com.university.carrental.dto.VehicleSearchCriteria;
import com.university.carrental.entity.Car;
import com.university.carrental.exception.InvalidDateRangeException;
import com.university.carrental.service.FleetService;
import com.university.carrental.service.PricingService;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

@Controller
public class VehicleController {

    private final FleetService fleetService;
    private final PricingService pricingService;

    public VehicleController(FleetService fleetService, PricingService pricingService) {
        this.fleetService = fleetService;
        this.pricingService = pricingService;
    }

    @GetMapping("/vehicles")
    public String listVehicles(@ModelAttribute("criteria") VehicleSearchCriteria criteria, Model model) {
        try {
            List<Car> vehicles = fleetService.searchAvailableVehicles(criteria);
            model.addAttribute("vehicles", vehicles);
        } catch (InvalidDateRangeException ex) {
            model.addAttribute("vehicles", List.of());
            model.addAttribute("searchError", ex.getMessage());
        }
        return "vehicle-search";
    }

    @GetMapping("/quote")
    public String routeQuotePage() {
        return "route-quote";
    }

    @GetMapping("/quote/calculate")
    @ResponseBody
    public ResponseEntity<?> calculateRouteQuote(
            @RequestParam String origin,
            @RequestParam String destination,
            @RequestParam(defaultValue = "4-seater") String vehicleType,
            @RequestParam(defaultValue = "ONE_WAY") String tripType
    ) {
        if (origin == null || origin.isBlank() || destination == null || destination.isBlank()) {
            return ResponseEntity.badRequest().body(Map.of("error", "Vui lòng nhập điểm đi và điểm đến."));
        }

        BigDecimal baseFare = switch (vehicleType.toUpperCase()) {
            case "7-SEATER" -> new BigDecimal("360000");
            case "16-SEATER" -> new BigDecimal("720000");
            case "29-SEATER" -> new BigDecimal("2250000");
            case "45-SEATER" -> new BigDecimal("2700000");
            case "SLEEPER" -> new BigDecimal("2840000");
            case "PICKUP" -> new BigDecimal("360000");
            case "LIMOUSINE" -> new BigDecimal("1350000");
            default -> new BigDecimal("270000");
        };

        int routeLength = Math.max(12, Math.abs(origin.trim().length() - destination.trim().length()) * 8 + 25);
        BigDecimal distanceFee = BigDecimal.valueOf(routeLength).multiply(new BigDecimal("11000"));
        BigDecimal oneWayTotal = baseFare.add(distanceFee).setScale(0, RoundingMode.HALF_UP);
        boolean roundTrip = "ROUND_TRIP".equalsIgnoreCase(tripType);
        BigDecimal finalPrice = roundTrip
                ? oneWayTotal.multiply(new BigDecimal("1.85")).setScale(0, RoundingMode.HALF_UP)
                : oneWayTotal;

        return ResponseEntity.ok(Map.of(
                "origin", origin.trim(),
                "destination", destination.trim(),
                "vehicleType", vehicleType,
                "tripType", roundTrip ? "Khứ hồi" : "Một chiều",
                "estimatedKm", routeLength,
                "estimatedPriceVnd", finalPrice
        ));
    }

    @GetMapping("/vehicles/{id}")
    public String vehicleDetail(
            @PathVariable Long id,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime pickupDatetime,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime returnDatetime,
            Model model
    ) {
        Car car = fleetService.getCarById(id);
        BookingForm bookingForm = (BookingForm) model.asMap().get("bookingForm");
        if (bookingForm == null) {
            bookingForm = new BookingForm();
            bookingForm.setCarId(car.getId());
            if (pickupDatetime != null) {
                bookingForm.setPickupDatetime(pickupDatetime);
            }
            if (returnDatetime != null) {
                bookingForm.setReturnDatetime(returnDatetime);
            }
        }

        model.addAttribute("car", car);
        model.addAttribute("bookingForm", bookingForm);
        model.addAttribute("addonOptions", pricingService.getAvailableAddOns());

        if (bookingForm.getPickupDatetime() != null && bookingForm.getReturnDatetime() != null) {
            try {
                PricingSummary summary = pricingService.calculatePricing(
                        car,
                        bookingForm.getPickupDatetime(),
                        bookingForm.getReturnDatetime(),
                        bookingForm.getSelectedAddons()
                );
                model.addAttribute("pricingSummary", summary);
            } catch (InvalidDateRangeException ex) {
                model.addAttribute("pricingError", ex.getMessage());
            }
        }

        return "vehicle-detail";
    }

    @GetMapping("/vehicles/{id}/pricing-preview")
    @ResponseBody
    public ResponseEntity<?> previewPricing(
            @PathVariable Long id,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime pickupDatetime,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime returnDatetime,
            @RequestParam(required = false) List<String> addons
    ) {
        try {
            Car car = fleetService.getCarById(id);
            PricingSummary summary = pricingService.calculatePricing(car, pickupDatetime, returnDatetime, addons);
            return ResponseEntity.ok(summary);
        } catch (InvalidDateRangeException ex) {
            return ResponseEntity.badRequest().body(Map.of("error", ex.getMessage()));
        }
    }
}