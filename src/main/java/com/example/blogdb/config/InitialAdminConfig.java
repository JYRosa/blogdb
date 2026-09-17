package com.example.blogdb.config;

import com.example.blogdb.entity.Admin;
import com.example.blogdb.repository.AdminRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class InitialAdminConfig {

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public CommandLineRunner createInitialAdmin(
            AdminRepository adminRepository,
            PasswordEncoder passwordEncoder,
            @Value("${app.initial-admin.username}") String username,
            @Value("${app.initial-admin.password}") String password
    ) {
        return args -> {
            if (!adminRepository.existsByUsername(username)) {
                adminRepository.save(new Admin(username, passwordEncoder.encode(password)));
            }
        };
    }
}
