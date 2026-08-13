export interface EtudiantDashboard {
  etudiantNom: string;
  etudiantPrenom: string;
  etudiantMatricule: string;
  etudiantNiveau: string;

  // Thème (null si pas encore soumis)
  themeId: number | null;
  themeTitre: string | null;
  themeDomaine: string | null;
  themeStatut: string | null;

  // Encadreur
  encadreurNom: string | null;
  encadreurPrenom: string | null;
  encadreurEmail: string | null;
  encadreurSpecialite: string | null;

  // Kanban
  tachesTotal: number;
  tachesTerminees: number;
  tachesEnCours: number;
  tachesAFaire: number;

  // Rapport
  rapportSoumis: boolean;
}
