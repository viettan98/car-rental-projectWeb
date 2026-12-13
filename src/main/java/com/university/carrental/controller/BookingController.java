package com.university.carrental.controller;

import com.university.carrental.dto.BookingForm;
import com.university.carrental.entity.Booking;
import com.university.carrental.exception.BookingConflictException;
import com.university.carrental.exception.InvalidDateRangeException;
import com.university.carrental.exception.ResourceNotFoundException;
import com.university.carrental.service.BookingService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/bookings")
public class BookingController {

    private final BookingService bookingService;

    public BookingController(BookingService bookingService) {
        this.bookingService = bookingService;
    }

    @PostMapping
    public String createBooking(
            @Valid @ModelAttribute("bookingForm") BookingForm form,
            BindingResult bindingResult,
            RedirectAttributes redirectAttributes
    ) {
        if (bindingResult.hasErrors()) {
            String message = bindingResult.getAllErrors().get(0).getDefaultMessage();
            redirectAttributes.addFlashAttribute("bookingError", message);
            redirectAttributes.addFlashAttribute("bookingForm", form);
            return "redirect:/vehicles/" + form.getCarId();
        }

        try {
            Booking created = bookingService.createBooking(form);
            redirectAttributes.addFlashAttribute("bookingSuccess", "Booking created successfully. Code: " + created.getBookingCode());
            return "redirect:/bookings/lookup?code=" + created.getBookingCode();
        } catch (InvalidDateRangeException | BookingConflictException | ResourceNotFoundException ex) {
            redirectAttributes.addFlashAttribute("bookingError", ex.getMessage());
            redirectAttributes.addFlashAttribute("bookingForm", form);
            return "redirect:/vehicles/" + form.getCarId();
        }
    }

    @GetMapping("/lookup")
    public String lookupBooking(@RequestParam(required = false) String code, Model model) {
        if (code != null && !code.isBlank()) {
            try {
                Booking booking = bookingService.findByBookingCode(code);
                model.addAttribute("booking", booking);
            } catch (ResourceNotFoundException ex) {
                model.addAttribute("lookupError", ex.getMessage());
            }
        }
        model.addAttribute("searchedCode", code);
        return "booking-lookup";
    }
}