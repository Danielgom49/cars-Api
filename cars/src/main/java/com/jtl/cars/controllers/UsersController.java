package com.jtl.cars.controllers;

import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.jtl.cars.Models.Users;
import com.jtl.cars.Repository.UsersRepository;
import java.util.List;

@RestController
@RequestMapping("api/users")
public class UsersController {
    private UsersRepository usersRepository;
    private PasswordEncoder passwordEncoder = null;

    public UsersController(UsersRepository usersRepository, PasswordEncoder passwordEncoder) {
        this.usersRepository = usersRepository;
        this.passwordEncoder = passwordEncoder;
    }

    // Obtener todo los usuarios
    @GetMapping
    public List<Users> ListUser(){
        return usersRepository.findAll();
    }

    // Obtener los usuarios por ID
    @GetMapping("/{id}")
    public ResponseEntity<Users> getUser(@PathVariable Long id) {
        return usersRepository.findById(id)
            .map(ResponseEntity::ok)
            .orElse(ResponseEntity.notFound().build());
    }

    // Agregar usuario
    @PostMapping("/register")
    public ResponseEntity<Users> creatUsers(@RequestBody Users users){
        try{
            // Validaciones básicas
            if (users.getUsername() == null || users.getUsername().isEmpty() || users.getEmail() == null || users.getEmail().isEmpty() || users.getPassword() == null || users.getPassword().isEmpty()) {
                ResponseEntity.badRequest().body("Todos los campos son requeridos");
                return ResponseEntity.badRequest().build();
            }

            Users user = new Users();
            user.setUsername(users.getUsername());
            user.setEmail(users.getEmail());
            user.setUser_type(users.getUser_type() != null ? users.getUser_type() : 2); // Default 2
            
            // Hashea la contraseña ANTES de guardar
            user.setPassword(passwordEncoder.encode(users.getPassword()));
            
            return ResponseEntity.ok(usersRepository.save(user));   
        }catch (Exception e){
            return ResponseEntity.badRequest().build();
        }
    }

    // Actualizar usuario
    @PutMapping("/{id}")
    public ResponseEntity<?> updateUser(@PathVariable Long id, @RequestBody Users updateUsers) {
        return usersRepository.findById(id)
            .map(user -> {
                // Validaciones
                if (updateUsers.getUsername() == null || updateUsers.getUsername().isEmpty() || 
                    updateUsers.getEmail() == null || updateUsers.getEmail().isEmpty()) {
                    return ResponseEntity.badRequest().body("Username y email son requeridos");
                }

                user.setUser_type(updateUsers.getUser_type() != null ? updateUsers.getUser_type() : user.getUser_type());
                user.setUsername(updateUsers.getUsername());
                user.setEmail(updateUsers.getEmail());
                
                // Solo actualiza password si se agregó uno nuevo
                if (updateUsers.getPassword() != null && !updateUsers.getPassword().isEmpty()) {
                    user.setPassword(passwordEncoder.encode(updateUsers.getPassword()));
                }
                
                return ResponseEntity.ok(usersRepository.save(user));
            }).orElse(ResponseEntity.notFound().build());
    }
    
}
