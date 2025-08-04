package com.jtl.cars.Security;

import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.jtl.cars.Models.Users;
import com.jtl.cars.Repository.UsersRepository;
import org.springframework.stereotype.Service;


@Service
public class UserDetailsServiceImpl implements UserDetailsService {
    private final PasswordEncoder passwordEncoder;

    private final UsersRepository usersRepository;
    // Constructor con inyección de dependencia
    public UserDetailsServiceImpl(PasswordEncoder passwordEncoder, UsersRepository usersRepository) {
        this.passwordEncoder = passwordEncoder;
        this.usersRepository = usersRepository;
    }

    public Users createOrUpdateUser(Users user, String plainPassword) {
        user.setPassword(passwordEncoder.encode(plainPassword)); // Hashea aquí
        return usersRepository.save(user);
    }


    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        // 1. Buscar el usuario en la base de datos
        Users user = usersRepository.findByUsername(username)
            .orElseThrow(() -> new UsernameNotFoundException("Usuario no encontrado: " + username));


        return User.builder()
            .username(user.getUsername())
            .password(user.getPassword())
            .build();
    }

    public UserDetails loadUserById(Long id) throws UsernameNotFoundException {
        Users user = usersRepository.findById(id)
            .orElseThrow(() -> new UsernameNotFoundException("Usuario no encontrado"));
        
        return User.builder()
            .username(user.getUsername())
            .password(user.getPassword())
            .build();
    }
}