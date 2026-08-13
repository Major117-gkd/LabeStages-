package com.labe.stages.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

public class ProfileDto {

    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class ProfileResponse {
        private String email;
        private String role;
        
        // Champs optionnels (Etudiant / Encadreur)
        private String nom;
        private String prenom;
        private String matricule;
        private String specialite;
    }

    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class UpdateInfoRequest {
        // Optionnels selon le type d'utilisateur
        private String nom;
        private String prenom;
        private String specialite;
    }

    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class UpdatePasswordRequest {
        @NotBlank(message = "L'ancien mot de passe est obligatoire")
        private String oldPassword;
        
        @NotBlank(message = "Le nouveau mot de passe est obligatoire")
        private String newPassword;
    }
}
