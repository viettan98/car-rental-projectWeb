package com.university.carrental.repository;

import com.university.carrental.entity.MaintenanceBlock;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface MaintenanceBlockRepository extends JpaRepository<MaintenanceBlock, Long> {

    List<MaintenanceBlock> findAllByOrderByStartDatetimeAsc();

    @Query("""
            SELECT COUNT(m) > 0 FROM MaintenanceBlock m
            WHERE m.car.id = :carId
              AND m.startDatetime < :endDatetime
              AND m.endDatetime > :startDatetime
            """)
    boolean existsOverlappingMaintenance(
            @Param("carId") Long carId,
            @Param("startDatetime") LocalDateTime startDatetime,
            @Param("endDatetime") LocalDateTime endDatetime
    );
}