package com.mms.userservice.config;

import java.util.Locale;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.mms.userservice.entity.User;
import com.mms.userservice.enums.UserRole;
import com.mms.userservice.repository.UserRepository;

@Configuration
public class AdminBootstrapConfig {

    @Value("${app.bootstrap-admin.enabled:false}")
    private boolean enabled;

    @Value("${app.bootstrap-admin.email:}")
    private String email;

    @Value("${app.bootstrap-admin.password:}")
    private String password;

    @Bean
    public CommandLineRunner createInitialAdmin(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder) {

        return args -> {

            if (!enabled) {
                return;
            }

            if (email.isBlank() || password.isBlank()) {
                throw new IllegalStateException(
                    "Admin bootstrap credentials are missing"
                );
            }

            String normalizedEmail =
                    email.trim().toLowerCase(Locale.ROOT);

            if (userRepository.existsByEmail(normalizedEmail)) {
                System.out.println("Initial admin already exists.");
                return;
            }

            User admin = new User();

            admin.setFirstName("System");
            admin.setLastName("Administrator");
            admin.setEmail(normalizedEmail);
            admin.setPassword(passwordEncoder.encode(password));
            admin.setRole(UserRole.ADMIN);

            userRepository.save(admin);

            System.out.println("Initial admin account created.");
        };
    }
}
