package com.university.carrental.controller;

import com.university.carrental.service.FleetService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class HomeController {

    private final FleetService fleetService;

    public HomeController(FleetService fleetService) {
        this.fleetService = fleetService;
    }

    @GetMapping("/")
    public String home(Model model) {
        model.addAttribute("featuredVehicles", fleetService.getAllCars());
        return "home";
    }
}