package com.jtl.cars.Repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.jtl.cars.Models.Users;

// Envío de users con tipo de dato
public interface UsersRepository extends JpaRepository<Users, Long>{
    // Método para buscar usuario por nombre de usuario
    Optional<Users> findByUsername(String username);

}
