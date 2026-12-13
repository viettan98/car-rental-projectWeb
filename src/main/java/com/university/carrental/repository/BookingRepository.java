package com.university.carrental.repository;

import com.university.carrental.entity.Booking;
import com.university.carrental.entity.BookingStatus;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface BookingRepository extends JpaRepository<Booking, Long> {

    Optional<Booking> findByBookingCodeIgnoreCase(String bookingCode);

    List<Booking> findAllByOrderByCreatedAtDesc();

    List<Booking> findByUserIdOrCustomerEmailIgnoreCaseOrderByCreatedAtDesc(Long userId, String customerEmail);

    List<Booking> findByCarIdAndStatusInOrderByPickupDatetimeAsc(Long carId, List<BookingStatus> statuses);

    List<Booking> findByCarIdOrderByPickupDatetimeDesc(Long carId);

    @Query("""
            SELECT COUNT(b) > 0 FROM Booking b
            WHERE b.car.id = :carId
              AND b.status IN :activeStatuses
              AND b.pickupDatetime < :endDatetime
              AND b.returnDatetime > :startDatetime
            """)
    boolean existsOverlappingBooking(
            @Param("carId") Long carId,
            @Param("activeStatuses") List<BookingStatus> activeStatuses,
            @Param("startDatetime") LocalDateTime startDatetime,
            @Param("endDatetime") LocalDateTime endDatetime
    );
}