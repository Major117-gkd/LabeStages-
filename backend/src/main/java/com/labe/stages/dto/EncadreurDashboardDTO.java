package com.labe.stages.dto;

import java.util.List;

public class EncadreurDashboardDTO {

    private String encadreurNom;
    private String encadreurEmail;
    private String encadreurSpecialite;
    private int disponibilite;

    // Stats
    private long nombreProjetsSuivis;
    private long nombreProjetsEnAttente;
    private long nombreProjetsValides;
    private long nombreProjetsRejetes;
    private long nombreProjetsSoutenus;

    // Liste des thèmes supervisés (pour le résumé)
    private List<ThemeResume> themes;

    public EncadreurDashboardDTO() {}

    public static class ThemeResume {
        private Long id;
        private String titre;
        private String domaine;
        private String statut;
        private String etudiantNom;
        private String etudiantPrenom;
        private boolean rapportSoumis;

        public ThemeResume() {}

        public Long getId() { return id; }
        public void setId(Long id) { this.id = id; }

        public String getTitre() { return titre; }
        public void setTitre(String titre) { this.titre = titre; }

        public String getDomaine() { return domaine; }
        public void setDomaine(String domaine) { this.domaine = domaine; }

        public String getStatut() { return statut; }
        public void setStatut(String statut) { this.statut = statut; }

        public String getEtudiantNom() { return etudiantNom; }
        public void setEtudiantNom(String etudiantNom) { this.etudiantNom = etudiantNom; }

        public String getEtudiantPrenom() { return etudiantPrenom; }
        public void setEtudiantPrenom(String etudiantPrenom) { this.etudiantPrenom = etudiantPrenom; }

        public boolean isRapportSoumis() { return rapportSoumis; }
        public void setRapportSoumis(boolean rapportSoumis) { this.rapportSoumis = rapportSoumis; }
    }

    // Getters / Setters
    public String getEncadreurNom() { return encadreurNom; }
    public void setEncadreurNom(String encadreurNom) { this.encadreurNom = encadreurNom; }

    public String getEncadreurEmail() { return encadreurEmail; }
    public void setEncadreurEmail(String encadreurEmail) { this.encadreurEmail = encadreurEmail; }

    public String getEncadreurSpecialite() { return encadreurSpecialite; }
    public void setEncadreurSpecialite(String encadreurSpecialite) { this.encadreurSpecialite = encadreurSpecialite; }

    public int getDisponibilite() { return disponibilite; }
    public void setDisponibilite(int disponibilite) { this.disponibilite = disponibilite; }

    public long getNombreProjetsSuivis() { return nombreProjetsSuivis; }
    public void setNombreProjetsSuivis(long nombreProjetsSuivis) { this.nombreProjetsSuivis = nombreProjetsSuivis; }

    public long getNombreProjetsEnAttente() { return nombreProjetsEnAttente; }
    public void setNombreProjetsEnAttente(long nombreProjetsEnAttente) { this.nombreProjetsEnAttente = nombreProjetsEnAttente; }

    public long getNombreProjetsValides() { return nombreProjetsValides; }
    public void setNombreProjetsValides(long nombreProjetsValides) { this.nombreProjetsValides = nombreProjetsValides; }

    public long getNombreProjetsRejetes() { return nombreProjetsRejetes; }
    public void setNombreProjetsRejetes(long nombreProjetsRejetes) { this.nombreProjetsRejetes = nombreProjetsRejetes; }

    public long getNombreProjetsSoutenus() { return nombreProjetsSoutenus; }
    public void setNombreProjetsSoutenus(long nombreProjetsSoutenus) { this.nombreProjetsSoutenus = nombreProjetsSoutenus; }

    public List<ThemeResume> getThemes() { return themes; }
    public void setThemes(List<ThemeResume> themes) { this.themes = themes; }
}
