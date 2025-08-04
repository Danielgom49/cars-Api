package com.jtl.cars.Repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.jtl.cars.Models.Cars;

// Envío de cars con tipo de dato
public interface CarsRepository extends JpaRepository<Cars, Long> {
    
}
