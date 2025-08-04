package com.jtl.cars.controllers;

import com.jtl.cars.DTO.LoginDOT;
import com.jtl.cars.Models.Users;
import com.jtl.cars.Repository.UsersRepository;
import com.jtl.cars.Security.JwtService;

import java.util.HashMap;
import java.util.Map;

import javax.naming.AuthenticationException;

import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final UsersRepository usersRepository;

    public AuthController(AuthenticationManager authenticationManager, JwtService jwtService, UsersRepository usersRepository) {
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
        this.usersRepository = usersRepository;
    }
    
    @PostMapping("/login")
    public ResponseEntity<Map<String, Object>> login(@RequestBody LoginDOT loginDTO) throws AuthenticationException {
        Authentication authentication = authenticationManager.authenticate(
            new UsernamePasswordAuthenticationToken(
                loginDTO.getUsername(),
                loginDTO.getPassword()
            )
        );   
         String username = authentication.getName();

        Users user = usersRepository.findByUsername(username)
        .orElseThrow(() -> new UsernameNotFoundException("Usuario no encontrado"));

        String token = jwtService.generateToken(user.getId().toString());

            Map<String, Object> response = new HashMap<>();
                response.put("token", "Bearer " + token);
                response.put("userId", user.getId());
            
            return ResponseEntity.ok(response);
    }
}