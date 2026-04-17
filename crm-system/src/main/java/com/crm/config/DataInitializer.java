package com.crm.config;

import com.crm.entity.Role;
import com.crm.entity.User;
import com.crm.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class DataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        seedSuperAdmin();
    }

    private void seedSuperAdmin() {
        String superAdminEmail = "superadmin@crm.com";
        if (!userRepository.existsByEmail(superAdminEmail)) {
            User superAdmin = User.builder()
                    .name("Super Admin")
                    .email(superAdminEmail)
                    .password(passwordEncoder.encode("SuperAdmin@123"))
                    .role(Role.SUPER_ADMIN)
                    .isActive(true)
                    .build();
            userRepository.save(superAdmin);
            log.info("========================================");
            log.info("  SUPER ADMIN SEEDED SUCCESSFULLY");
            log.info("  Email   : {}", superAdminEmail);
            log.info("  Password: SuperAdmin@123");
            log.info("  ⚠  CHANGE THE PASSWORD IN PRODUCTION!");
            log.info("========================================");
        } else {
            log.info("Super admin already exists — skipping seed.");
        }
    }
}
