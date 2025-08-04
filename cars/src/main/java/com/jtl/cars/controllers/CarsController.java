package com.jtl.cars.controllers;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.jtl.cars.Models.Cars;
import com.jtl.cars.Repository.CarsRepository;

import java.util.List;


@RestController
@RequestMapping("api/cars")
public class CarsController {
    // Dependencias
    @Autowired
    private CarsRepository carsRepository;

    // Obtener todos los carros
    @GetMapping
    public List<Cars> listCars() {
        return carsRepository.findAll();
    }

    // Obtener los carros por ID
    @GetMapping("/{id}")
    public ResponseEntity<Cars> getCars(@PathVariable Long id) {
        return carsRepository.findById(id)
            .map(ResponseEntity::ok)
            .orElse(ResponseEntity.notFound().build());
    }

    // Agregar carro
    @PostMapping
    public ResponseEntity<Cars> createCars(@RequestBody Cars car ){
        Cars savedCar = carsRepository.save(car);
        return ResponseEntity.ok(savedCar);
    }

    // Actualizar carro
    @PutMapping("/{id}")
    public ResponseEntity<Cars> updateCar(@PathVariable Long id, @RequestBody Cars updateCars) {
        return carsRepository.findById(id)
            .map(car -> {
                car.setBrand(updateCars.getBrand());
                car.setModel(updateCars.getModel());
                car.setPlate(updateCars.getPlate());
                car.setYear(updateCars.getYear());
                car.setColor(updateCars.getColor());
                car.setUser(updateCars.getUser());
                return ResponseEntity.ok(carsRepository.save(car));
            })
            .orElse(ResponseEntity.notFound().build());
    }

    // Actualizar estado carro
    @PutMapping("/{id}/delete")
    public ResponseEntity<Cars> deleteCar(@PathVariable Long id, @RequestBody Cars deleteCar) {
        return carsRepository.findById(id)
            .map(car -> {
                car.setState(deleteCar.getState());
                return ResponseEntity.ok(carsRepository.save(car));
            }).orElse(ResponseEntity.notFound().build());
    }
}
