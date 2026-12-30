
package com.example.demo;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import org.springframework.security.crypto.password.PasswordEncoder;

@Component
public class AdminAccountInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Value("${app.admin.email:}")
    private String adminEmail;

    @Value("${app.admin.password:}")
    private String adminPassword;

    public AdminAccountInitializer(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {

        if (adminEmail.isBlank() || adminPassword.isBlank()) {
            System.out.println(
                "Admin account setup skipped: credentials not configured."
            );
            return;
        }

        var existingUser = userRepository.findByEmail(adminEmail);

        if (existingUser.isPresent()) {
            AppUser existingUserAccount = existingUser.get();

            if ("ADMIN".equals(existingUserAccount.getRole())) {
                System.out.println("Admin account already exists.");
                return;
            }

            throw new IllegalStateException(
                "Configured admin email belongs to a non-admin account. "
                + "No role changes were made."
            );
        }

        AppUser admin = new AppUser();
        admin.setName("Krikbuzz Admin");
        admin.setEmail(adminEmail);
        admin.setPassword(passwordEncoder.encode(adminPassword));
        admin.setRole("ADMIN");

        userRepository.save(admin);

        System.out.println("Admin account created successfully.");
    }
}
