package com.college.demo.service;

import com.college.demo.entity.VehicleEntity;
import com.college.demo.exception.ResourceNotFoundException;
import com.college.demo.repository.VehicleJpaRepository;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Demonstrates Spring IoC and Constructor Dependency Injection.
 */
@Service
public class VehicleService {

    private final VehicleJpaRepository repository;

    public VehicleService(VehicleJpaRepository repository) {
        this.repository = repository;
    }

    public List<VehicleEntity> getAll() {
        return repository.findAll();
    }

    public VehicleEntity getById(int id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Vehicle not found with id " + id));
    }

    public List<VehicleEntity> getAvailable(Integer minSeats) {
        if (minSeats != null && minSeats > 0) {
            return repository.findAvailableWithMinSeats(minSeats);
        }
        return repository.findByStatusJpql("AVAILABLE");
    }

    public VehicleEntity create(VehicleEntity vehicle) {
        vehicle.setVehicleId(null);
        vehicle.setVehicleNumber(vehicle.getVehicleNumber().trim().toUpperCase());
        return repository.save(vehicle);
    }

    public VehicleEntity update(int id, VehicleEntity updated) {
        VehicleEntity existing = getById(id);
        existing.setVehicleNumber(updated.getVehicleNumber().trim().toUpperCase());
        existing.setVehicleModel(updated.getVehicleModel().trim());
        existing.setVehicleType(updated.getVehicleType().trim());
        existing.setSeatingCapacity(updated.getSeatingCapacity());
        existing.setAvailabilityStatus(updated.getAvailabilityStatus());
        return repository.save(existing);
    }

    public void delete(int id) {
        VehicleEntity existing = getById(id);
        repository.delete(existing);
    }
}
