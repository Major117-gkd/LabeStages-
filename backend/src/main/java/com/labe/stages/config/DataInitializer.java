package com.labe.stages.config;

import com.labe.stages.entity.Role;
import com.labe.stages.entity.User;
import com.labe.stages.repository.UserRepository;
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
    @SuppressWarnings("null")
    public void run(String... args) {
        // Créer un compte ADMIN par défaut s'il n'en existe aucun
        if (!userRepository.existsByRole(Role.ADMIN)) {
            User admin = User.builder()
                    .email("admin@univ-labe.edu.gn")
                    .password(passwordEncoder.encode("Admin123!"))
                    .role(Role.ADMIN)
                    .build();
            userRepository.save(admin);
            log.info("✅ Compte administrateur créé : admin@univ-labe.edu.gn");
        }

        // Ajout d'un nouvel admin à la demande de l'utilisateur
        if (userRepository.findByEmail("admin2@univ-labe.edu.gn").isEmpty()) {
            User admin2 = User.builder()
                    .email("admin2@univ-labe.edu.gn")
                    .password(passwordEncoder.encode("Admin456!"))
                    .role(Role.ADMIN)
                    .build();
            userRepository.save(admin2);
            log.info("✅ Nouveau compte administrateur créé : admin2@univ-labe.edu.gn");
        }
    }
}
