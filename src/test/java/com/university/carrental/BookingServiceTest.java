package com.university.carrental;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

import com.university.carrental.dto.BookingForm;
import com.university.carrental.entity.Booking;
import com.university.carrental.entity.BookingStatus;
import com.university.carrental.entity.Car;
import com.university.carrental.entity.CarStatus;
import com.university.carrental.exception.BookingConflictException;
import com.university.carrental.exception.InvalidDateRangeException;
import com.university.carrental.repository.BookingRepository;
import com.university.carrental.repository.CarRepository;
import com.university.carrental.repository.MaintenanceBlockRepository;
import com.university.carrental.service.BookingService;
import com.university.carrental.service.PricingService;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class BookingServiceTest {

    @Mock
    private BookingRepository bookingRepository;

    @Mock
    private CarRepository carRepository;

    @Mock
    private MaintenanceBlockRepository maintenanceBlockRepository;

    private PricingService pricingService;
    private BookingService bookingService;
    private Car sampleCar;

    @BeforeEach
    void setUp() {
        pricingService = new PricingService();
        bookingService = new BookingService(
                bookingRepository,
                carRepository,
                maintenanceBlockRepository,
                pricingService
        );
        sampleCar = new Car();
        sampleCar.setId(1L);
        sampleCar.setLicensePlate("51A-10101");
        sampleCar.setMake("Toyota");
        sampleCar.setModel("Corolla Altis");
        sampleCar.setDailyRate(new BigDecimal("50.00"));
        sampleCar.setDepositAmount(new BigDecimal("200.00"));
        sampleCar.setStatus(CarStatus.AVAILABLE);
    }

    @Test
    void shouldRejectWhenReturnDateIsBeforeOrEqualToPickupDate() {
        LocalDateTime pickup = LocalDateTime.of(2026, 12, 20, 10, 0);
        LocalDateTime sameTime = LocalDateTime.of(2026, 12, 20, 10, 0);
        LocalDateTime earlierTime = LocalDateTime.of(2026, 12, 19, 10, 0);

        assertThrows(InvalidDateRangeException.class,
                () -> pricingService.validateDateRange(pickup, sameTime));
        assertThrows(InvalidDateRangeException.class,
                () -> pricingService.validateDateRange(pickup, earlierTime));
    }

    @Test
    void shouldPreventOverlappingActiveBookings() {
        LocalDateTime start = LocalDateTime.of(2026, 12, 20, 9, 0);
        LocalDateTime end = LocalDateTime.of(2026, 12, 22, 9, 0);

        when(carRepository.findByIdForUpdate(1L)).thenReturn(Optional.of(sampleCar));
        when(bookingRepository.existsOverlappingBooking(
                eq(1L),
                eq(BookingStatus.activeBlockingStatuses()),
                eq(start),
                eq(end)
        )).thenReturn(true);

        BookingForm form = new BookingForm();
        form.setCarId(1L);
        form.setCustomerName("Jane Doe");
        form.setCustomerEmail("jane@example.com");
        form.setCustomerPhone("0909000111");
        form.setPickupDatetime(start);
        form.setReturnDatetime(end);

        assertThrows(BookingConflictException.class, () -> bookingService.createBooking(form));
    }

    @Test
    void shouldRejectBookingWhenMaintenanceBlockOverlaps() {
        LocalDateTime start = LocalDateTime.of(2026, 12, 20, 9, 0);
        LocalDateTime end = LocalDateTime.of(2026, 12, 21, 9, 0);

        when(carRepository.findByIdForUpdate(1L)).thenReturn(Optional.of(sampleCar));
        when(bookingRepository.existsOverlappingBooking(any(), any(), any(), any())).thenReturn(false);
        when(maintenanceBlockRepository.existsOverlappingMaintenance(1L, start, end)).thenReturn(true);

        BookingForm form = new BookingForm();
        form.setCarId(1L);
        form.setCustomerName("Jane Doe");
        form.setCustomerEmail("jane@example.com");
        form.setCustomerPhone("0909000111");
        form.setPickupDatetime(start);
        form.setReturnDatetime(end);

        assertThrows(BookingConflictException.class, () -> bookingService.createBooking(form));
    }

    @Test
    void shouldFreeDatesAfterBookingCancellation() {
        Booking booking = new Booking();
        booking.setId(10L);
        booking.setCar(sampleCar);
        booking.setStatus(BookingStatus.CONFIRMED);

        when(bookingRepository.findById(10L)).thenReturn(Optional.of(booking));
        when(bookingRepository.save(any(Booking.class))).thenAnswer(inv -> inv.getArgument(0));

        Booking cancelled = bookingService.cancelBooking(10L);
        assertEquals(BookingStatus.CANCELLED, cancelled.getStatus());

        LocalDateTime start = LocalDateTime.of(2026, 12, 20, 9, 0);
        LocalDateTime end = LocalDateTime.of(2026, 12, 21, 9, 0);
        when(bookingRepository.existsOverlappingBooking(
                eq(1L),
                eq(List.of(BookingStatus.PENDING, BookingStatus.CONFIRMED, BookingStatus.ACTIVE)),
                eq(start),
                eq(end)
        )).thenReturn(false);
        when(maintenanceBlockRepository.existsOverlappingMaintenance(1L, start, end)).thenReturn(false);

        assertTrue(bookingService.isVehicleAvailable(1L, start, end));
    }

    @Test
    void shouldCalculatePricingWithAddonsAndCreateBooking() {
        LocalDateTime start = LocalDateTime.of(2026, 12, 20, 8, 0);
        LocalDateTime end = LocalDateTime.of(2026, 12, 22, 8, 0);

        when(carRepository.findByIdForUpdate(1L)).thenReturn(Optional.of(sampleCar));
        when(bookingRepository.existsOverlappingBooking(any(), any(), any(), any())).thenReturn(false);
        when(maintenanceBlockRepository.existsOverlappingMaintenance(any(), any(), any())).thenReturn(false);
        when(bookingRepository.findByBookingCodeIgnoreCase(any())).thenReturn(Optional.empty());
        when(bookingRepository.save(any(Booking.class))).thenAnswer(inv -> inv.getArgument(0));

        BookingForm form = new BookingForm();
        form.setCarId(1L);
        form.setCustomerName("John Smith");
        form.setCustomerEmail("john@example.com");
        form.setCustomerPhone("0909000222");
        form.setPickupDatetime(start);
        form.setReturnDatetime(end);
        form.setSelectedAddons(List.of("GPS"));

        Booking created = bookingService.createBooking(form);
        assertNotNull(created.getBookingCode());
        assertEquals(2, created.getRentalDays());
        assertEquals(new BigDecimal("100.00"), created.getBaseRentalCost());
        assertEquals(new BigDecimal("16.00"), created.getAddonsCost());
        assertEquals(new BigDecimal("116.00"), created.getTotalRentalCost());
        assertEquals(new BigDecimal("200.00"), created.getDepositAmount());
        assertFalse(created.getBookingCode().isBlank());
    }
}