package com.university.carrental.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import org.springframework.format.annotation.DateTimeFormat;

public class BookingForm {

    @NotNull(message = "Vehicle ID is required.")
    private Long carId;

    @NotBlank(message = "Customer name is required.")
    private String customerName;

    @NotBlank(message = "Customer email is required.")
    @Email(message = "Please enter a valid email address.")
    private String customerEmail;

    @NotBlank(message = "Customer phone is required.")
    private String customerPhone;

    @NotNull(message = "Pickup date and time is required.")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
    private LocalDateTime pickupDatetime;

    @NotNull(message = "Return date and time is required.")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
    private LocalDateTime returnDatetime;

    private List<String> selectedAddons = new ArrayList<>();

    public Long getCarId() {
        return carId;
    }

    public void setCarId(Long carId) {
        this.carId = carId;
    }

    public String getCustomerName() {
        return customerName;
    }

    public void setCustomerName(String customerName) {
        this.customerName = customerName;
    }

    public String getCustomerEmail() {
        return customerEmail;
    }

    public void setCustomerEmail(String customerEmail) {
        this.customerEmail = customerEmail;
    }

    public String getCustomerPhone() {
        return customerPhone;
    }

    public void setCustomerPhone(String customerPhone) {
        this.customerPhone = customerPhone;
    }

    public LocalDateTime getPickupDatetime() {
        return pickupDatetime;
    }

    public void setPickupDatetime(LocalDateTime pickupDatetime) {
        this.pickupDatetime = pickupDatetime;
    }

    public LocalDateTime getReturnDatetime() {
        return returnDatetime;
    }

    public void setReturnDatetime(LocalDateTime returnDatetime) {
        this.returnDatetime = returnDatetime;
    }

    public List<String> getSelectedAddons() {
        return selectedAddons;
    }

    public void setSelectedAddons(List<String> selectedAddons) {
        this.selectedAddons = selectedAddons;
    }
}