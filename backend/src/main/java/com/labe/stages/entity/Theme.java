package com.labe.stages.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDateTime;

@Entity
@Table(name = "themes")
public class Theme {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Le titre est obligatoire")
    @Column(unique = true, nullable = false)
    private String titre;

    @NotBlank(message = "La description est obligatoire")
    @Column(length = 2000)
    private String description;

    @NotBlank(message = "Le domaine est obligatoire")
    private String domaine;

    @NotNull(message = "Le statut est obligatoire")
    @Enumerated(EnumType.STRING)
    private StatutTheme statut = StatutTheme.EN_ATTENTE;

    @NotNull(message = "L'étudiant est obligatoire")
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "etudiant_id", nullable = false)
    private Etudiant etudiant;

    @NotNull(message = "L'encadreur est obligatoire")
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "encadreur_id", nullable = false)
    private Encadreur encadreur;

    @Column(name = "date_creation", updatable = false)
    private LocalDateTime dateCreation;

    @Column(name = "rapport_path")
    private String rapportPath;

    @PrePersist
    public void prePersist() {
        this.dateCreation = LocalDateTime.now();
        if (this.statut == null) this.statut = StatutTheme.EN_ATTENTE;
    }

    public Theme() {}

    // Getters / Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getTitre() { return titre; }
    public void setTitre(String titre) { this.titre = titre; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getDomaine() { return domaine; }
    public void setDomaine(String domaine) { this.domaine = domaine; }

    public StatutTheme getStatut() { return statut; }
    public void setStatut(StatutTheme statut) { this.statut = statut; }

    public Etudiant getEtudiant() { return etudiant; }
    public void setEtudiant(Etudiant etudiant) { this.etudiant = etudiant; }

    public Encadreur getEncadreur() { return encadreur; }
    public void setEncadreur(Encadreur encadreur) { this.encadreur = encadreur; }

    public LocalDateTime getDateCreation() { return dateCreation; }
    public void setDateCreation(LocalDateTime dateCreation) { this.dateCreation = dateCreation; }

    public String getRapportPath() { return rapportPath; }
    public void setRapportPath(String rapportPath) { this.rapportPath = rapportPath; }
}
