package com.labe.stages.controller;

import com.labe.stages.dto.ProfileDto.*;
import com.labe.stages.entity.Encadreur;
import com.labe.stages.entity.Etudiant;
import com.labe.stages.entity.Role;
import com.labe.stages.entity.User;
import com.labe.stages.repository.EncadreurRepository;
import com.labe.stages.repository.EtudiantRepository;
import com.labe.stages.repository.UserRepository;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.Optional;

@RestController
@RequestMapping("/api/v1/profile")
@RequiredArgsConstructor
public class ProfileController {

    private final UserRepository userRepository;
    private final EtudiantRepository etudiantRepository;
    private final EncadreurRepository encadreurRepository;
    private final PasswordEncoder passwordEncoder;

    @GetMapping
    public ResponseEntity<ProfileResponse> getProfile() {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        User user = userRepository.findByEmail(email).orElseThrow();

        ProfileResponse.ProfileResponseBuilder builder = ProfileResponse.builder()
                .email(user.getEmail())
                .role(user.getRole().name());

        if (user.getRole() == Role.ETUDIANT) {
            Optional<Etudiant> etudiant = etudiantRepository.findByEmail(email);
            etudiant.ifPresent(e -> builder
                    .nom(e.getNom())
                    .prenom(e.getPrenom())
                    .matricule(e.getMatricule()));
        } else if (user.getRole() == Role.ENCADREUR) {
            Optional<Encadreur> encadreur = encadreurRepository.findByEmail(email);
            encadreur.ifPresent(e -> builder
                    .nom(e.getNom())
                    .specialite(e.getSpecialite()));
        }

        return ResponseEntity.ok(builder.build());
    }

    @PutMapping("/info")
    @SuppressWarnings("null")
    public ResponseEntity<ProfileResponse> updateInfo(@RequestBody UpdateInfoRequest request) {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        User user = userRepository.findByEmail(email).orElseThrow();

        if (user.getRole() == Role.ETUDIANT) {
            etudiantRepository.findByEmail(email).ifPresent(e -> {
                if (request.getNom() != null && !request.getNom().isBlank()) e.setNom(request.getNom());
                if (request.getPrenom() != null && !request.getPrenom().isBlank()) e.setPrenom(request.getPrenom());
                etudiantRepository.save(e);
            });
        } else if (user.getRole() == Role.ENCADREUR) {
            encadreurRepository.findByEmail(email).ifPresent(e -> {
                if (request.getNom() != null && !request.getNom().isBlank()) e.setNom(request.getNom());
                if (request.getSpecialite() != null && !request.getSpecialite().isBlank()) e.setSpecialite(request.getSpecialite());
                encadreurRepository.save(e);
            });
        }

        // Return updated profile
        return getProfile();
    }

    @PutMapping("/password")
    public ResponseEntity<Void> updatePassword(@Valid @RequestBody UpdatePasswordRequest request) {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        User user = userRepository.findByEmail(email).orElseThrow();

        if (!passwordEncoder.matches(request.getOldPassword(), user.getPassword())) {
            throw new com.labe.stages.exception.BusinessException("L'ancien mot de passe est incorrect.");
        }

        user.setPassword(passwordEncoder.encode(request.getNewPassword()));
        userRepository.save(user);

        return ResponseEntity.noContent().build();
    }
}
