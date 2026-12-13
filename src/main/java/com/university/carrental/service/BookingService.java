package com.university.carrental.service;

import com.university.carrental.dto.BookingForm;
import com.university.carrental.dto.PricingSummary;
import com.university.carrental.entity.Booking;
import com.university.carrental.entity.BookingStatus;
import com.university.carrental.entity.Car;
import com.university.carrental.entity.CarStatus;
import com.university.carrental.exception.BookingConflictException;
import com.university.carrental.exception.ResourceNotFoundException;
import com.university.carrental.repository.BookingRepository;
import com.university.carrental.repository.CarRepository;
import com.university.carrental.repository.MaintenanceBlockRepository;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class BookingService {

    private final BookingRepository bookingRepository;
    private final CarRepository carRepository;
    private final MaintenanceBlockRepository maintenanceBlockRepository;
    private final PricingService pricingService;

    public BookingService(
            BookingRepository bookingRepository,
            CarRepository carRepository,
            MaintenanceBlockRepository maintenanceBlockRepository,
            PricingService pricingService
    ) {
        this.bookingRepository = bookingRepository;
        this.carRepository = carRepository;
        this.maintenanceBlockRepository = maintenanceBlockRepository;
        this.pricingService = pricingService;
    }

    @Transactional(readOnly = true)
    public boolean isVehicleAvailable(Long carId, LocalDateTime startDatetime, LocalDateTime endDatetime) {
        pricingService.validateDateRange(startDatetime, endDatetime);
        boolean hasBookingOverlap = bookingRepository.existsOverlappingBooking(
                carId,
                BookingStatus.activeBlockingStatuses(),
                startDatetime,
                endDatetime
        );
        boolean hasMaintenanceOverlap = maintenanceBlockRepository.existsOverlappingMaintenance(
                carId,
                startDatetime,
                endDatetime
        );
        return !hasBookingOverlap && !hasMaintenanceOverlap;
    }

    @Transactional
    public Booking createBooking(BookingForm form) {
        pricingService.validateDateRange(form.getPickupDatetime(), form.getReturnDatetime());

        Car car = carRepository.findByIdForUpdate(form.getCarId())
                .orElseThrow(() -> new ResourceNotFoundException("Vehicle not found with ID: " + form.getCarId()));

        if (car.getStatus() != CarStatus.AVAILABLE) {
            throw new BookingConflictException("Selected vehicle is not available for rental.");
        }

        boolean hasBookingOverlap = bookingRepository.existsOverlappingBooking(
                car.getId(),
                BookingStatus.activeBlockingStatuses(),
                form.getPickupDatetime(),
                form.getReturnDatetime()
        );
        if (hasBookingOverlap) {
            throw new BookingConflictException("Vehicle already has an active booking during the requested dates.");
        }

        boolean hasMaintenanceOverlap = maintenanceBlockRepository.existsOverlappingMaintenance(
                car.getId(),
                form.getPickupDatetime(),
                form.getReturnDatetime()
        );
        if (hasMaintenanceOverlap) {
            throw new BookingConflictException("Vehicle is scheduled for maintenance during the requested dates.");
        }

        PricingSummary pricing = pricingService.calculatePricing(
                car,
                form.getPickupDatetime(),
                form.getReturnDatetime(),
                form.getSelectedAddons()
        );

        Booking booking = new Booking();
        booking.setBookingCode(generateUniqueBookingCode());
        booking.setCar(car);
        booking.setCustomerName(form.getCustomerName().trim());
        booking.setCustomerEmail(form.getCustomerEmail().trim());
        booking.setCustomerPhone(form.getCustomerPhone().trim());
        booking.setPickupDatetime(form.getPickupDatetime());
        booking.setReturnDatetime(form.getReturnDatetime());
        booking.setRentalDays(pricing.rentalDays());
        booking.setBaseRentalCost(pricing.baseRentalCost());
        booking.setAddonsCost(pricing.addonsCost());
        booking.setTotalRentalCost(pricing.totalRentalCost());
        booking.setDepositAmount(pricing.depositAmount());
        booking.setSelectedAddons(String.join(",", pricing.appliedAddons()));
        booking.setStatus(BookingStatus.PENDING);

        return bookingRepository.save(booking);
    }

    @Transactional(readOnly = true)
    public Booking findByBookingCode(String bookingCode) {
        if (bookingCode == null || bookingCode.isBlank()) {
            throw new ResourceNotFoundException("Booking code must not be empty.");
        }
        return bookingRepository.findByBookingCodeIgnoreCase(bookingCode.trim())
                .orElseThrow(() -> new ResourceNotFoundException("No booking found with code: " + bookingCode.trim()));
    }

    @Transactional(readOnly = true)
    public List<Booking> findAllBookings() {
        return bookingRepository.findAllByOrderByCreatedAtDesc();
    }

    @Transactional
    public Booking approveBooking(Long bookingId) {
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new ResourceNotFoundException("Booking not found with ID: " + bookingId));
        if (booking.getStatus() == BookingStatus.CANCELLED || booking.getStatus() == BookingStatus.COMPLETED) {
            throw new BookingConflictException("Cannot approve a booking with status: " + booking.getStatus());
        }
        booking.setStatus(BookingStatus.CONFIRMED);
        return bookingRepository.save(booking);
    }

    @Transactional
    public Booking cancelBooking(Long bookingId) {
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new ResourceNotFoundException("Booking not found with ID: " + bookingId));
        if (booking.getStatus() == BookingStatus.COMPLETED) {
            throw new BookingConflictException("Completed bookings cannot be cancelled.");
        }
        booking.setStatus(BookingStatus.CANCELLED);
        return bookingRepository.save(booking);
    }

    private String generateUniqueBookingCode() {
        String code;
        do {
            String suffix = UUID.randomUUID().toString().replace("-", "").substring(0, 8).toUpperCase();
            code = "BK-" + suffix;
        } while (bookingRepository.findByBookingCodeIgnoreCase(code).isPresent());
        return code;
    }
}