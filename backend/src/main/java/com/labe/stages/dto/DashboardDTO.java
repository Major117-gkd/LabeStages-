package com.labe.stages.dto;

public class DashboardDTO {
    private long nombreEtudiants;
    private long nombreEncadreurs;
    private long nombreThemesTotal;
    private long nombreThemesValides;
    private long nombreThemesEnAttente;
    private long nombreThemesRejetes;
    private long nombreThemesSoutenus;
    private long etudiantsSansTheme;
    private long encadreursSatures;
    private java.util.List<ThemeRecent> themesRecents;

    public static class ThemeRecent {
        private Long id;
        private String titre;
        private String statut;
        private String etudiantNom;
        private String etudiantPrenom;
        private String encadreurNom;
        private String dateCreation;

        public ThemeRecent() {}

        public Long getId() { return id; }
        public void setId(Long id) { this.id = id; }
        public String getTitre() { return titre; }
        public void setTitre(String titre) { this.titre = titre; }
        public String getStatut() { return statut; }
        public void setStatut(String statut) { this.statut = statut; }
        public String getEtudiantNom() { return etudiantNom; }
        public void setEtudiantNom(String etudiantNom) { this.etudiantNom = etudiantNom; }
        public String getEtudiantPrenom() { return etudiantPrenom; }
        public void setEtudiantPrenom(String etudiantPrenom) { this.etudiantPrenom = etudiantPrenom; }
        public String getEncadreurNom() { return encadreurNom; }
        public void setEncadreurNom(String encadreurNom) { this.encadreurNom = encadreurNom; }
        public String getDateCreation() { return dateCreation; }
        public void setDateCreation(String dateCreation) { this.dateCreation = dateCreation; }
    }

    public DashboardDTO() {}

    public DashboardDTO(long nombreEtudiants, long nombreEncadreurs, long nombreThemesTotal,
                         long nombreThemesValides, long nombreThemesEnAttente,
                         long nombreThemesRejetes, long nombreThemesSoutenus,
                         long etudiantsSansTheme, long encadreursSatures) {
        this.nombreEtudiants = nombreEtudiants;
        this.nombreEncadreurs = nombreEncadreurs;
        this.nombreThemesTotal = nombreThemesTotal;
        this.nombreThemesValides = nombreThemesValides;
        this.nombreThemesEnAttente = nombreThemesEnAttente;
        this.nombreThemesRejetes = nombreThemesRejetes;
        this.nombreThemesSoutenus = nombreThemesSoutenus;
        this.etudiantsSansTheme = etudiantsSansTheme;
        this.encadreursSatures = encadreursSatures;
    }

    public long getNombreEtudiants() { return nombreEtudiants; }
    public void setNombreEtudiants(long nombreEtudiants) { this.nombreEtudiants = nombreEtudiants; }

    public long getNombreEncadreurs() { return nombreEncadreurs; }
    public void setNombreEncadreurs(long nombreEncadreurs) { this.nombreEncadreurs = nombreEncadreurs; }

    public long getNombreThemesTotal() { return nombreThemesTotal; }
    public void setNombreThemesTotal(long nombreThemesTotal) { this.nombreThemesTotal = nombreThemesTotal; }

    public long getNombreThemesValides() { return nombreThemesValides; }
    public void setNombreThemesValides(long nombreThemesValides) { this.nombreThemesValides = nombreThemesValides; }

    public long getNombreThemesEnAttente() { return nombreThemesEnAttente; }
    public void setNombreThemesEnAttente(long nombreThemesEnAttente) { this.nombreThemesEnAttente = nombreThemesEnAttente; }

    public long getNombreThemesRejetes() { return nombreThemesRejetes; }
    public void setNombreThemesRejetes(long nombreThemesRejetes) { this.nombreThemesRejetes = nombreThemesRejetes; }

    public long getNombreThemesSoutenus() { return nombreThemesSoutenus; }
    public void setNombreThemesSoutenus(long nombreThemesSoutenus) { this.nombreThemesSoutenus = nombreThemesSoutenus; }

    public long getEtudiantsSansTheme() { return etudiantsSansTheme; }
    public void setEtudiantsSansTheme(long etudiantsSansTheme) { this.etudiantsSansTheme = etudiantsSansTheme; }

    public long getEncadreursSatures() { return encadreursSatures; }
    public void setEncadreursSatures(long encadreursSatures) { this.encadreursSatures = encadreursSatures; }

    public java.util.List<ThemeRecent> getThemesRecents() { return themesRecents; }
    public void setThemesRecents(java.util.List<ThemeRecent> themesRecents) { this.themesRecents = themesRecents; }
}
