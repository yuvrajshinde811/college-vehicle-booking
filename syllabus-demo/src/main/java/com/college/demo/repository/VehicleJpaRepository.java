package com.college.demo.repository;

import com.college.demo.entity.VehicleEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface VehicleJpaRepository extends JpaRepository<VehicleEntity, Integer> {

    @Query("SELECT v FROM VehicleEntity v WHERE v.availabilityStatus = :status ORDER BY v.seatingCapacity ASC")
    List<VehicleEntity> findByStatusJpql(@Param("status") String status);

    @Query("SELECT v FROM VehicleEntity v WHERE v.seatingCapacity >= :minSeats AND v.availabilityStatus = 'AVAILABLE'")
    List<VehicleEntity> findAvailableWithMinSeats(@Param("minSeats") int minSeats);
}
