package com.university.carrental.service;

import com.university.carrental.dto.MaintenanceForm;
import com.university.carrental.dto.VehicleSearchCriteria;
import com.university.carrental.entity.Booking;
import com.university.carrental.entity.BookingStatus;
import com.university.carrental.entity.Car;
import com.university.carrental.entity.CarStatus;
import com.university.carrental.entity.MaintenanceBlock;
import com.university.carrental.entity.User;
import com.university.carrental.exception.BookingConflictException;
import com.university.carrental.exception.ResourceNotFoundException;
import com.university.carrental.repository.BookingRepository;
import com.university.carrental.repository.CarRepository;
import com.university.carrental.repository.MaintenanceBlockRepository;
import com.university.carrental.repository.UserRepository;
import java.math.BigDecimal;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class FleetService {

    private final CarRepository carRepository;
    private final BookingRepository bookingRepository;
    private final MaintenanceBlockRepository maintenanceBlockRepository;
    private final UserRepository userRepository;
    private final PricingService pricingService;

    public FleetService(
            CarRepository carRepository,
            BookingRepository bookingRepository,
            MaintenanceBlockRepository maintenanceBlockRepository,
            UserRepository userRepository,
            PricingService pricingService
    ) {
        this.carRepository = carRepository;
        this.bookingRepository = bookingRepository;
        this.maintenanceBlockRepository = maintenanceBlockRepository;
        this.userRepository = userRepository;
        this.pricingService = pricingService;
    }

    @Transactional(readOnly = true)
    public Car getCarById(Long id) {
        return carRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Vehicle not found with ID: " + id));
    }

    @Transactional(readOnly = true)
    public List<Car> getAllCars() {
        return carRepository.findAll();
    }

    @Transactional(readOnly = true)
    public List<Car> getCarsByOwner(Long ownerId) {
        return carRepository.findByOwnerId(ownerId);
    }

    @Transactional(readOnly = true)
    public List<Booking> getActiveBookingsForCar(Long carId) {
        return bookingRepository.findByCarIdAndStatusInOrderByPickupDatetimeAsc(
                carId,
                BookingStatus.activeBlockingStatuses()
        );
    }

    @Transactional(readOnly = true)
    public List<Car> searchAvailableVehicles(VehicleSearchCriteria criteria) {
        boolean hasPickup = criteria.getPickupDatetime() != null;
        boolean hasReturn = criteria.getReturnDatetime() != null;

        if (hasPickup || hasReturn) {
            pricingService.validateDateRange(criteria.getPickupDatetime(), criteria.getReturnDatetime());
        }

        List<Car> candidates = carRepository.searchByAttributes(
                CarStatus.AVAILABLE,
                criteria.getCategory(),
                criteria.getMinSeats(),
                criteria.getTransmission(),
                criteria.getMaxDailyRate()
        );

        if (!hasPickup) {
            return candidates;
        }

        return candidates.stream()
                .filter(car -> !bookingRepository.existsOverlappingBooking(
                        car.getId(),
                        BookingStatus.activeBlockingStatuses(),
                        criteria.getPickupDatetime(),
                        criteria.getReturnDatetime()
                ))
                .filter(car -> !maintenanceBlockRepository.existsOverlappingMaintenance(
                        car.getId(),
                        criteria.getPickupDatetime(),
                        criteria.getReturnDatetime()
                ))
                .toList();
    }

    @Transactional
    public Car createCar(
            String licensePlate,
            String make,
            String model,
            String category,
            Integer seatCount,
            String transmission,
            BigDecimal dailyRate,
            BigDecimal depositAmount,
            CarStatus status,
            Long ownerId,
            String description
    ) {
        Car car = new Car();
        car.setLicensePlate(licensePlate.trim().toUpperCase());
        car.setMake(make.trim());
        car.setModel(model.trim());
        car.setCategory(category.trim().toUpperCase());
        car.setSeatCount(seatCount);
        car.setTransmission(transmission.trim().toUpperCase());
        car.setDailyRate(dailyRate);
        car.setDepositAmount(depositAmount);
        car.setStatus(status != null ? status : CarStatus.AVAILABLE);
        car.setDescription(description != null ? description.trim() : "");
        if (ownerId != null) {
            User owner = userRepository.findById(ownerId)
                    .orElseThrow(() -> new ResourceNotFoundException("Owner not found with ID: " + ownerId));
            car.setOwner(owner);
        }
        return carRepository.save(car);
    }

    @Transactional
    public Car updateCar(
            Long id,
            String licensePlate,
            String make,
            String model,
            String category,
            Integer seatCount,
            String transmission,
            BigDecimal dailyRate,
            BigDecimal depositAmount,
            CarStatus status,
            String description
    ) {
        Car car = getCarById(id);
        car.setLicensePlate(licensePlate.trim().toUpperCase());
        car.setMake(make.trim());
        car.setModel(model.trim());
        car.setCategory(category.trim().toUpperCase());
        car.setSeatCount(seatCount);
        car.setTransmission(transmission.trim().toUpperCase());
        car.setDailyRate(dailyRate);
        car.setDepositAmount(depositAmount);
        car.setStatus(status);
        car.setDescription(description != null ? description.trim() : "");
        return carRepository.save(car);
    }

    @Transactional
    public void deleteCar(Long id) {
        Car car = getCarById(id);
        carRepository.delete(car);
    }

    @Transactional
    public Car updateCarStatus(Long carId, CarStatus status) {
        Car car = getCarById(carId);
        car.setStatus(status);
        return carRepository.save(car);
    }

    @Transactional
    public MaintenanceBlock addMaintenanceBlock(MaintenanceForm form) {
        pricingService.validateDateRange(form.getStartDatetime(), form.getEndDatetime());

        Car car = carRepository.findByIdForUpdate(form.getCarId())
                .orElseThrow(() -> new ResourceNotFoundException("Vehicle not found with ID: " + form.getCarId()));

        boolean hasBookingOverlap = bookingRepository.existsOverlappingBooking(
                car.getId(),
                BookingStatus.activeBlockingStatuses(),
                form.getStartDatetime(),
                form.getEndDatetime()
        );
        if (hasBookingOverlap) {
            throw new BookingConflictException("Cannot block maintenance during an existing active booking.");
        }

        boolean hasMaintenanceOverlap = maintenanceBlockRepository.existsOverlappingMaintenance(
                car.getId(),
                form.getStartDatetime(),
                form.getEndDatetime()
        );
        if (hasMaintenanceOverlap) {
            throw new BookingConflictException("Maintenance window overlaps with an existing maintenance block.");
        }

        MaintenanceBlock block = new MaintenanceBlock();
        block.setCar(car);
        block.setStartDatetime(form.getStartDatetime());
        block.setEndDatetime(form.getEndDatetime());
        block.setReason(form.getReason().trim());
        return maintenanceBlockRepository.save(block);
    }

    @Transactional(readOnly = true)
    public List<MaintenanceBlock> getAllMaintenanceBlocks() {
        return maintenanceBlockRepository.findAllByOrderByStartDatetimeAsc();
    }
}