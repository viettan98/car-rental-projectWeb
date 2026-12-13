package com.university.carrental.controller;

import com.university.carrental.dto.MaintenanceForm;
import com.university.carrental.entity.Booking;
import com.university.carrental.entity.BookingStatus;
import com.university.carrental.entity.Car;
import com.university.carrental.entity.CarStatus;
import com.university.carrental.entity.Role;
import com.university.carrental.entity.User;
import com.university.carrental.exception.BookingConflictException;
import com.university.carrental.exception.InvalidDateRangeException;
import com.university.carrental.exception.ResourceNotFoundException;
import com.university.carrental.service.BookingService;
import com.university.carrental.service.FleetService;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import java.math.BigDecimal;
import java.util.List;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin")
public class AdminController {

    private final BookingService bookingService;
    private final FleetService fleetService;

    public AdminController(BookingService bookingService, FleetService fleetService) {
        this.bookingService = bookingService;
        this.fleetService = fleetService;
    }

    private boolean isAuthorizedAdmin(HttpSession session) {
        User currentUser = (User) session.getAttribute("loggedInUser");
        return currentUser != null && currentUser.getRole() == Role.ADMIN;
    }

    @GetMapping
    public String dashboard(HttpSession session, Model model) {
        if (!isAuthorizedAdmin(session)) {
            return "redirect:/login";
        }
        if (!model.containsAttribute("maintenanceForm")) {
            model.addAttribute("maintenanceForm", new MaintenanceForm());
        }

        List<Booking> allBookings = bookingService.findAllBookings();
        List<Car> allCars = fleetService.getAllCars();
        List<Booking> bookedTrips = allBookings.stream()
                .filter(b -> BookingStatus.activeBlockingStatuses().contains(b.getStatus()))
                .toList();

        model.addAttribute("bookings", allBookings);
        model.addAttribute("bookedTrips", bookedTrips);
        model.addAttribute("cars", allCars);
        model.addAttribute("maintenanceBlocks", fleetService.getAllMaintenanceBlocks());
        model.addAttribute("carStatuses", CarStatus.values());
        return "admin-dashboard";
    }

    @PostMapping("/vehicles/create")
    public String createCar(
            HttpSession session,
            @RequestParam String licensePlate,
            @RequestParam String make,
            @RequestParam String modelName,
            @RequestParam String category,
            @RequestParam Integer seatCount,
            @RequestParam String transmission,
            @RequestParam BigDecimal dailyRate,
            @RequestParam BigDecimal depositAmount,
            @RequestParam CarStatus status,
            @RequestParam(required = false) Long ownerId,
            @RequestParam(required = false) String description,
            RedirectAttributes redirectAttributes
    ) {
        if (!isAuthorizedAdmin(session)) {
            return "redirect:/login";
        }
        try {
            fleetService.createCar(
                    licensePlate,
                    make,
                    modelName,
                    category,
                    seatCount,
                    transmission,
                    dailyRate,
                    depositAmount,
                    status,
                    ownerId,
                    description
            );
            redirectAttributes.addFlashAttribute("adminSuccess", "Đã thêm xe mới vào kho.");
        } catch (RuntimeException ex) {
            redirectAttributes.addFlashAttribute("adminError", ex.getMessage());
        }
        return "redirect:/admin";
    }

    @PostMapping("/vehicles/{id}/update")
    public String updateCar(
            HttpSession session,
            @PathVariable Long id,
            @RequestParam String licensePlate,
            @RequestParam String make,
            @RequestParam String modelName,
            @RequestParam String category,
            @RequestParam Integer seatCount,
            @RequestParam String transmission,
            @RequestParam BigDecimal dailyRate,
            @RequestParam BigDecimal depositAmount,
            @RequestParam CarStatus status,
            @RequestParam(required = false) String description,
            RedirectAttributes redirectAttributes
    ) {
        if (!isAuthorizedAdmin(session)) {
            return "redirect:/login";
        }
        try {
            fleetService.updateCar(
                    id,
                    licensePlate,
                    make,
                    modelName,
                    category,
                    seatCount,
                    transmission,
                    dailyRate,
                    depositAmount,
                    status,
                    description
            );
            redirectAttributes.addFlashAttribute("adminSuccess", "Đã cập nhật thông tin xe.");
        } catch (ResourceNotFoundException ex) {
            redirectAttributes.addFlashAttribute("adminError", ex.getMessage());
        }
        return "redirect:/admin";
    }

    @PostMapping("/vehicles/{id}/delete")
    public String deleteCar(HttpSession session, @PathVariable Long id, RedirectAttributes redirectAttributes) {
        if (!isAuthorizedAdmin(session)) {
            return "redirect:/login";
        }
        try {
            fleetService.deleteCar(id);
            redirectAttributes.addFlashAttribute("adminSuccess", "Đã xóa xe khỏi hệ thống.");
        } catch (RuntimeException ex) {
            redirectAttributes.addFlashAttribute("adminError", "Không thể xóa xe đang có lịch đặt hoặc lịch bảo trì.");
        }
        return "redirect:/admin";
    }

    @PostMapping("/bookings/{id}/approve")
    public String approveBooking(HttpSession session, @PathVariable Long id, RedirectAttributes redirectAttributes) {
        if (!isAuthorizedAdmin(session)) {
            return "redirect:/login";
        }
        try {
            bookingService.approveBooking(id);
            redirectAttributes.addFlashAttribute("adminSuccess", "Booking approved.");
        } catch (BookingConflictException | ResourceNotFoundException ex) {
            redirectAttributes.addFlashAttribute("adminError", ex.getMessage());
        }
        return "redirect:/admin";
    }

    @PostMapping("/bookings/{id}/cancel")
    public String cancelBooking(HttpSession session, @PathVariable Long id, RedirectAttributes redirectAttributes) {
        if (!isAuthorizedAdmin(session)) {
            return "redirect:/login";
        }
        try {
            bookingService.cancelBooking(id);
            redirectAttributes.addFlashAttribute("adminSuccess", "Booking cancelled and dates released.");
        } catch (BookingConflictException | ResourceNotFoundException ex) {
            redirectAttributes.addFlashAttribute("adminError", ex.getMessage());
        }
        return "redirect:/admin";
    }

    @PostMapping("/vehicles/{id}/status")
    public String updateVehicleStatus(
            HttpSession session,
            @PathVariable Long id,
            @RequestParam CarStatus status,
            RedirectAttributes redirectAttributes
    ) {
        if (!isAuthorizedAdmin(session)) {
            return "redirect:/login";
        }
        try {
            fleetService.updateCarStatus(id, status);
            redirectAttributes.addFlashAttribute("adminSuccess", "Vehicle status updated to " + status + ".");
        } catch (ResourceNotFoundException ex) {
            redirectAttributes.addFlashAttribute("adminError", ex.getMessage());
        }
        return "redirect:/admin";
    }

    @PostMapping("/maintenance")
    public String createMaintenanceBlock(
            HttpSession session,
            @Valid @ModelAttribute("maintenanceForm") MaintenanceForm form,
            BindingResult bindingResult,
            RedirectAttributes redirectAttributes
    ) {
        if (!isAuthorizedAdmin(session)) {
            return "redirect:/login";
        }
        if (bindingResult.hasErrors()) {
            redirectAttributes.addFlashAttribute("adminError", bindingResult.getAllErrors().get(0).getDefaultMessage());
            redirectAttributes.addFlashAttribute("maintenanceForm", form);
            return "redirect:/admin";
        }

        try {
            fleetService.addMaintenanceBlock(form);
            redirectAttributes.addFlashAttribute("adminSuccess", "Maintenance block scheduled.");
        } catch (InvalidDateRangeException | BookingConflictException | ResourceNotFoundException ex) {
            redirectAttributes.addFlashAttribute("adminError", ex.getMessage());
            redirectAttributes.addFlashAttribute("maintenanceForm", form);
        }
        return "redirect:/admin";
    }
}