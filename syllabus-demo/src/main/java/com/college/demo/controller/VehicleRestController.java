package com.college.demo.controller;

import com.college.demo.entity.VehicleEntity;
import com.college.demo.service.VehicleService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

/**
 * Spring MVC REST Controller demonstrating GET, POST, PUT, DELETE endpoints
 * and Bean Validation on VehicleEntity.
 */
@RestController
@RequestMapping("/api/vehicles")
public class VehicleRestController {

    private final VehicleService vehicleService;

    public VehicleRestController(VehicleService vehicleService) {
        this.vehicleService = vehicleService;
    }

    @GetMapping
    public List<VehicleEntity> getAllVehicles() {
        return vehicleService.getAll();
    }

    @GetMapping("/{id}")
    public VehicleEntity getVehicleById(@PathVariable("id") int id) {
        return vehicleService.getById(id);
    }

    @GetMapping("/available")
    public List<VehicleEntity> getAvailableVehicles(@RequestParam(name = "minSeats", required = false) Integer minSeats) {
        return vehicleService.getAvailable(minSeats);
    }

    @PostMapping
    public ResponseEntity<VehicleEntity> createVehicle(@Valid @RequestBody VehicleEntity vehicle) {
        VehicleEntity saved = vehicleService.create(vehicle);
        return ResponseEntity.status(HttpStatus.CREATED).body(saved);
    }

    @PutMapping("/{id}")
    public VehicleEntity updateVehicle(@PathVariable("id") int id, @Valid @RequestBody VehicleEntity vehicle) {
        return vehicleService.update(id, vehicle);
    }

    @DeleteMapping("/{id}")
    public Map<String, Object> deleteVehicle(@PathVariable("id") int id) {
        vehicleService.delete(id);
        return Map.of("deleted", true, "vehicleId", id);
    }
}
