package com.labe.stages.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.PositiveOrZero;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "encadreurs")
public class Encadreur {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Le nom est obligatoire")
    private String nom;

    @NotBlank(message = "L'e-mail est obligatoire")
    @Email(message = "Format d'e-mail invalide")
    @Column(unique = true, nullable = false)
    private String email;

    @NotBlank(message = "La spécialité est obligatoire")
    private String specialite;

    @PositiveOrZero(message = "La disponibilité doit être un nombre positif ou nul")
    private Integer disponibilite = 0;

    @Column(name = "date_creation", updatable = false)
    private LocalDateTime dateCreation;

    @OneToMany(mappedBy = "encadreur")
    @JsonIgnore
    private List<Theme> themes = new ArrayList<>();

    @PrePersist
    public void prePersist() {
        this.dateCreation = LocalDateTime.now();
        if (this.disponibilite == null) this.disponibilite = 0;
    }

    public Encadreur() {}

    public Encadreur(Long id, String nom, String email, String specialite, Integer disponibilite) {
        this.id = id;
        this.nom = nom;
        this.email = email;
        this.specialite = specialite;
        this.disponibilite = disponibilite;
    }

    // Getters / Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getNom() { return nom; }
    public void setNom(String nom) { this.nom = nom; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getSpecialite() { return specialite; }
    public void setSpecialite(String specialite) { this.specialite = specialite; }

    public Integer getDisponibilite() { return disponibilite; }
    public void setDisponibilite(Integer disponibilite) { this.disponibilite = disponibilite; }

    public LocalDateTime getDateCreation() { return dateCreation; }
    public void setDateCreation(LocalDateTime dateCreation) { this.dateCreation = dateCreation; }

    public List<Theme> getThemes() { return themes; }
    public void setThemes(List<Theme> themes) { this.themes = themes; }

    @Transient
    public int getNombreProjetsSuivis() {
        return themes == null ? 0 : themes.size();
    }
}
