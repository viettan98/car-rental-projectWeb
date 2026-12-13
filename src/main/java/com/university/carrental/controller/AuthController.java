package com.university.carrental.controller;

import com.university.carrental.entity.Booking;
import com.university.carrental.entity.Role;
import com.university.carrental.entity.User;
import com.university.carrental.repository.BookingRepository;
import com.university.carrental.service.AuthService;
import jakarta.servlet.http.HttpSession;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class AuthController {

    private final AuthService authService;
    private final BookingRepository bookingRepository;

    public AuthController(AuthService authService, BookingRepository bookingRepository) {
        this.authService = authService;
        this.bookingRepository = bookingRepository;
    }

    @GetMapping("/login")
    public String loginPage(HttpSession session) {
        User currentUser = (User) session.getAttribute("loggedInUser");
        if (currentUser != null) {
            return redirectByRole(currentUser.getRole());
        }
        return "login";
    }

    @PostMapping("/login")
    public String processLogin(
            @RequestParam String email,
            @RequestParam String password,
            HttpSession session,
            RedirectAttributes redirectAttributes
    ) {
        Optional<User> userOpt = authService.authenticate(email, password);
        if (userOpt.isEmpty()) {
            redirectAttributes.addFlashAttribute("loginError", "Email hoặc mật khẩu không đúng.");
            return "redirect:/login";
        }
        User user = userOpt.get();
        session.setAttribute("loggedInUser", user);
        return redirectByRole(user.getRole());
    }

    @GetMapping("/my-bookings")
    public String customerBookings(HttpSession session, Model model) {
        User currentUser = (User) session.getAttribute("loggedInUser");
        if (currentUser == null) {
            return "redirect:/login";
        }
        List<Booking> myBookings = bookingRepository.findByUserIdOrCustomerEmailIgnoreCaseOrderByCreatedAtDesc(
                currentUser.getId(),
                currentUser.getEmail()
        );
        model.addAttribute("myBookings", myBookings);
        return "customer-bookings";
    }

    @PostMapping("/logout")
    public String logout(HttpSession session) {
        if (session != null) {
            session.invalidate();
        }
        return "redirect:/";
    }

    private String redirectByRole(Role role) {
        if (role == Role.ADMIN) {
            return "redirect:/admin";
        }
        if (role == Role.STAFF) {
            return "redirect:/staff";
        }
        return "redirect:/";
    }
}