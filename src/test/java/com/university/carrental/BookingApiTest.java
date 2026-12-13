package com.university.carrental;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

import com.university.carrental.controller.BookingController;
import com.university.carrental.entity.Booking;
import com.university.carrental.entity.BookingStatus;
import com.university.carrental.exception.BookingConflictException;
import com.university.carrental.service.BookingService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(BookingController.class)
class BookingApiTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private BookingService bookingService;

    @Test
    void shouldRedirectAfterSuccessfulBookingCreation() throws Exception {
        Booking created = new Booking();
        created.setBookingCode("BK-99887766");
        created.setStatus(BookingStatus.PENDING);

        when(bookingService.createBooking(any())).thenReturn(created);

        mockMvc.perform(post("/bookings")
                        .param("carId", "1")
                        .param("customerName", "Alice")
                        .param("customerEmail", "alice@example.com")
                        .param("customerPhone", "0901112233")
                        .param("pickupDatetime", "2026-12-20T09:00:00")
                        .param("returnDatetime", "2026-12-21T09:00:00"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/bookings/lookup?code=BK-99887766"));
    }

    @Test
    void shouldRedirectBackOnBookingConflict() throws Exception {
        when(bookingService.createBooking(any()))
                .thenThrow(new BookingConflictException("Vehicle already has an active booking during the requested dates."));

        mockMvc.perform(post("/bookings")
                        .param("carId", "1")
                        .param("customerName", "Alice")
                        .param("customerEmail", "alice@example.com")
                        .param("customerPhone", "0901112233")
                        .param("pickupDatetime", "2026-12-20T09:00:00")
                        .param("returnDatetime", "2026-12-21T09:00:00"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/vehicles/1"));
    }

    @Test
    void shouldRenderBookingLookupView() throws Exception {
        mockMvc.perform(get("/bookings/lookup"))
                .andExpect(status().isOk())
                .andExpect(view().name("booking-lookup"))
                .andExpect(model().attributeExists("searchedCode"));
    }
}