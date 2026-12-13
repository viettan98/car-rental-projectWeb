package com.university.carrental.repository;

import com.university.carrental.entity.Car;
import com.university.carrental.entity.CarStatus;
import jakarta.persistence.LockModeType;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface CarRepository extends JpaRepository<Car, Long> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT c FROM Car c WHERE c.id = :id")
    Optional<Car> findByIdForUpdate(@Param("id") Long id);

    List<Car> findByOwnerId(Long ownerId);

    @Query("""
            SELECT c FROM Car c
            WHERE c.status = :status
              AND (:category IS NULL OR :category = '' OR UPPER(c.category) = UPPER(:category))
              AND (:minSeats IS NULL OR c.seatCount >= :minSeats)
              AND (:transmission IS NULL OR :transmission = '' OR UPPER(c.transmission) = UPPER(:transmission))
              AND (:maxDailyRate IS NULL OR c.dailyRate <= :maxDailyRate)
            ORDER BY c.dailyRate ASC, c.id ASC
            """)
    List<Car> searchByAttributes(
            @Param("status") CarStatus status,
            @Param("category") String category,
            @Param("minSeats") Integer minSeats,
            @Param("transmission") String transmission,
            @Param("maxDailyRate") BigDecimal maxDailyRate
    );
}