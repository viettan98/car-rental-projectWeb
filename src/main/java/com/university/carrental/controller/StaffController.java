package com.university.carrental.controller;

import com.university.carrental.entity.Booking;
import com.university.carrental.entity.Car;
import com.university.carrental.entity.Role;
import com.university.carrental.entity.User;
import com.university.carrental.service.FleetService;
import jakarta.servlet.http.HttpSession;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/staff")
public class StaffController {

    private final FleetService fleetService;

    public StaffController(FleetService fleetService) {
        this.fleetService = fleetService;
    }

    @GetMapping
    public String staffDashboard(HttpSession session, Model model) {
        User currentUser = (User) session.getAttribute("loggedInUser");
        if (currentUser == null) {
            return "redirect:/login";
        }
        if (currentUser.getRole() != Role.STAFF && currentUser.getRole() != Role.ADMIN) {
            return "redirect:/";
        }

        List<Car> ownedCars = currentUser.getRole() == Role.ADMIN
                ? fleetService.getAllCars()
                : fleetService.getCarsByOwner(currentUser.getId());

        Map<Long, List<Booking>> activeBookingsByCar = new LinkedHashMap<>();
        for (Car car : ownedCars) {
            activeBookingsByCar.put(car.getId(), fleetService.getActiveBookingsForCar(car.getId()));
        }

        model.addAttribute("staffUser", currentUser);
        model.addAttribute("ownedCars", ownedCars);
        model.addAttribute("activeBookingsByCar", activeBookingsByCar);
        return "staff-dashboard";
    }
}