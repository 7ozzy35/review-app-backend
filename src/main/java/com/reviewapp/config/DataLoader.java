package com.reviewapp.config;

import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import com.reviewapp.entity.User;
import com.reviewapp.enums.Role;
import com.reviewapp.repository.UserRepository;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * H2 in-memory DB her yeniden başlatmada sıfırlanır.
 * Geliştirme kolaylığı için varsayılan admin kullanıcısı oluşturur.
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class DataLoader implements CommandLineRunner {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        if (userRepository.count() == 0) {
            User admin = User.builder()
                    .username("admin")
                    .email("admin@example.com")
                    .password(passwordEncoder.encode("admin1234"))
                    .firstName("Admin")
                    .lastName("User")
                    .role(Role.ADMIN)
                    .build();
            userRepository.save(admin);
            log.info("Varsayılan admin kullanıcısı oluşturuldu (admin / admin1234)");
        }
    }
}
