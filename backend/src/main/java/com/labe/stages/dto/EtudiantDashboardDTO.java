package com.labe.stages.dto;

public class EtudiantDashboardDTO {

    private String etudiantNom;
    private String etudiantPrenom;
    private String etudiantMatricule;
    private String etudiantNiveau;

    // Thème
    private Long themeId;
    private String themeTitre;
    private String themeDomaine;
    private String themeStatut;

    // Encadreur
    private String encadreurNom;
    private String encadreurPrenom;
    private String encadreurEmail;
    private String encadreurSpecialite;

    // Kanban
    private long tachesTotal;
    private long tachesTerminees;
    private long tachesEnCours;
    private long tachesAFaire;

    // Rapport
    private boolean rapportSoumis;

    public EtudiantDashboardDTO() {}

    // Getters / Setters
    public String getEtudiantNom() { return etudiantNom; }
    public void setEtudiantNom(String etudiantNom) { this.etudiantNom = etudiantNom; }

    public String getEtudiantPrenom() { return etudiantPrenom; }
    public void setEtudiantPrenom(String etudiantPrenom) { this.etudiantPrenom = etudiantPrenom; }

    public String getEtudiantMatricule() { return etudiantMatricule; }
    public void setEtudiantMatricule(String etudiantMatricule) { this.etudiantMatricule = etudiantMatricule; }

    public String getEtudiantNiveau() { return etudiantNiveau; }
    public void setEtudiantNiveau(String etudiantNiveau) { this.etudiantNiveau = etudiantNiveau; }

    public Long getThemeId() { return themeId; }
    public void setThemeId(Long themeId) { this.themeId = themeId; }

    public String getThemeTitre() { return themeTitre; }
    public void setThemeTitre(String themeTitre) { this.themeTitre = themeTitre; }

    public String getThemeDomaine() { return themeDomaine; }
    public void setThemeDomaine(String themeDomaine) { this.themeDomaine = themeDomaine; }

    public String getThemeStatut() { return themeStatut; }
    public void setThemeStatut(String themeStatut) { this.themeStatut = themeStatut; }

    public String getEncadreurNom() { return encadreurNom; }
    public void setEncadreurNom(String encadreurNom) { this.encadreurNom = encadreurNom; }

    public String getEncadreurPrenom() { return encadreurPrenom; }
    public void setEncadreurPrenom(String encadreurPrenom) { this.encadreurPrenom = encadreurPrenom; }

    public String getEncadreurEmail() { return encadreurEmail; }
    public void setEncadreurEmail(String encadreurEmail) { this.encadreurEmail = encadreurEmail; }

    public String getEncadreurSpecialite() { return encadreurSpecialite; }
    public void setEncadreurSpecialite(String encadreurSpecialite) { this.encadreurSpecialite = encadreurSpecialite; }

    public long getTachesTotal() { return tachesTotal; }
    public void setTachesTotal(long tachesTotal) { this.tachesTotal = tachesTotal; }

    public long getTachesTerminees() { return tachesTerminees; }
    public void setTachesTerminees(long tachesTerminees) { this.tachesTerminees = tachesTerminees; }

    public long getTachesEnCours() { return tachesEnCours; }
    public void setTachesEnCours(long tachesEnCours) { this.tachesEnCours = tachesEnCours; }

    public long getTachesAFaire() { return tachesAFaire; }
    public void setTachesAFaire(long tachesAFaire) { this.tachesAFaire = tachesAFaire; }

    public boolean isRapportSoumis() { return rapportSoumis; }
    public void setRapportSoumis(boolean rapportSoumis) { this.rapportSoumis = rapportSoumis; }
}
