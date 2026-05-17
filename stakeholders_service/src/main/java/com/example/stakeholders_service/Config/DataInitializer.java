package com.example.stakeholders_service.Config;

import com.example.stakeholders_service.Model.Role;
import com.example.stakeholders_service.Model.User;
import com.example.stakeholders_service.Repository.UserRepository;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/**
 * Zamena za nekadasnji data.sql.
 *
 *
 * Lozinke:
 *   marija   -> marija123
 *   nenad    -> nenad123
 *   teodora  -> teodora123
 *   srdjan   -> srdjan123
 */
@Component
public class DataInitializer implements ApplicationRunner {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public DataInitializer(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(ApplicationArguments args) {
        insertIfNotExists(1L, "marija",  "marija123",  "marija@example.com",  Role.TOURIST, "Marija",  "Todorovic");
        insertIfNotExists(2L, "nenad",   "nenad123",   "nenad@example.com",   Role.ADMIN,   "Nenad",   "Lukic");
        insertIfNotExists(3L, "teodora", "teodora123", "teodora@example.com", Role.TOURIST, "Teodora", "Pesic");
        insertIfNotExists(4L, "srdjan",  "srdjan123",  "srdjan@example.com",  Role.GUIDE,   "Srđan",   "Sancanin");
    }

    private void insertIfNotExists(Long id, String username, String rawPassword, String email,
                                   Role role, String firstName, String lastName) {
        if (!userRepository.existsByUsername(username)) {
            User user = new User(
                    username,
                    passwordEncoder.encode(rawPassword),
                    email,
                    role,
                    firstName,
                    lastName,
                    null, null, null,
                    false
            );
            user.setUserId(id);  // eksplicitno setujemo ID da se poklapa sa auth-service
            userRepository.save(user);
            System.out.println("[DataInitializer] Kreiran korisnik: " + username + " (id=" + id + ")");
        }
    }
}