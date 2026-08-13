package com.labe.stages.controller;

import com.labe.stages.entity.Role;
import com.labe.stages.entity.User;
import com.labe.stages.repository.UserRepository;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin/users")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
public class AdminController {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @GetMapping
    public ResponseEntity<List<UserDto>> listUsers() {
        List<UserDto> users = userRepository.findAll().stream()
                .map(u -> new UserDto(u.getId(), u.getEmail(), u.getRole().name()))
                .toList();
        return ResponseEntity.ok(users);
    }

    @PostMapping
    @SuppressWarnings("null")
    public ResponseEntity<UserDto> createUser(@Valid @RequestBody CreateUserRequest req) {
        if (userRepository.findByEmail(req.getEmail()).isPresent()) {
            throw new com.labe.stages.exception.BusinessException("L'e-mail '" + req.getEmail() + "' est déjà utilisé");
        }
        Role role = Role.valueOf(req.getRole());
        User user = User.builder()
                .email(req.getEmail())
                .password(passwordEncoder.encode(req.getPassword()))
                .role(role)
                .build();
        User saved = userRepository.save(user);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(new UserDto(saved.getId(), saved.getEmail(), saved.getRole().name()));
    }

    @DeleteMapping("/{id}")
    @SuppressWarnings("null")
    public ResponseEntity<Void> deleteUser(@PathVariable Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new com.labe.stages.exception.ResourceNotFoundException("Utilisateur introuvable avec l'id : " + id));
        if (user.getRole() == Role.ADMIN) {
            throw new com.labe.stages.exception.BusinessException("Impossible de supprimer le compte administrateur");
        }
        userRepository.delete(user);
        return ResponseEntity.noContent().build();
    }

    // --- DTOs ---
    public record UserDto(Long id, String email, String role) {}

    @Data @Builder @AllArgsConstructor @NoArgsConstructor
    public static class CreateUserRequest {
        @Email(message = "Format d'e-mail invalide")
        @NotBlank(message = "L'e-mail est obligatoire")
        private String email;

        @NotBlank(message = "Le mot de passe est obligatoire")
        private String password;

        @NotNull(message = "Le rôle est obligatoire")
        private String role; // ADMIN, ETUDIANT, ENCADREUR
    }
}
