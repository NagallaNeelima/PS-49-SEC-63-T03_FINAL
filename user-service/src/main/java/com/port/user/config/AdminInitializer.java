
package com.port.user.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.port.user.entity.User;
import com.port.user.repository.UserRepository;

@Configuration
public class AdminInitializer {

    @Bean
    public CommandLineRunner createAdmin(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder,
            @Value("${app.admin.username:admin}") String username,
            @Value("${app.admin.password:}") String password) {

        return args -> {

            if (password == null || password.isBlank()) {
                System.out.println(
                    "Admin not created: configure app.admin.password"
                );
                return;
            }

            if (!userRepository.existsByUsername(username)) {

                User admin = new User();

                admin.setUsername(username);
                admin.setPassword(passwordEncoder.encode(password));
                admin.setRole("ADMIN");

                userRepository.save(admin);

                System.out.println("ADMIN account created successfully.");
            } else {
                System.out.println("ADMIN account already exists.");
            }
        };
    }
}
