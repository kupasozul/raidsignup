package com.example.raidsignup.conf;

import com.example.raidsignup.data.entity.Role;
import com.example.raidsignup.data.entity.User;
import com.example.raidsignup.data.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class AdminAccountInitializer implements ApplicationRunner {
    private static final Logger log = LoggerFactory.getLogger(AdminAccountInitializer.class);

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final String adminUsername;
    private final String adminPassword;

    public AdminAccountInitializer(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder,
            @Value("${app.admin.username:}") String adminUsername,
            @Value("${app.admin.password:}") String adminPassword
    ) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.adminUsername = adminUsername;
        this.adminPassword = adminPassword;
    }

    @Override
    public void run(ApplicationArguments args) {
        if (adminUsername.isBlank() || adminPassword.isBlank()) {
            log.warn("Admin bootstrap skipped; configure RAID_ADMIN_USERNAME and RAID_ADMIN_PASSWORD");
            return;
        }

        userRepository.findByUsername(adminUsername).ifPresentOrElse(
                user -> {
                    if (!user.getRoles().contains(Role.ROLE_ADMIN)) {
                        throw new IllegalStateException(
                                "Configured admin username belongs to a non-admin user"
                        );
                    }
                },
                () -> {
                    User admin = new User();
                    admin.setUsername(adminUsername);
                    admin.setPasswordHash(passwordEncoder.encode(adminPassword));
                    admin.getRoles().add(Role.ROLE_ADMIN);
                    userRepository.save(admin);
                }
        );
    }
}