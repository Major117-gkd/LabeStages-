export interface ThemeResume {
  id: number;
  titre: string;
  domaine: string;
  statut: string;
  etudiantNom: string;
  etudiantPrenom: string;
  rapportSoumis: boolean;
}

export interface EncadreurDashboard {
  encadreurNom: string;
  encadreurEmail: string;
  encadreurSpecialite: string;
  disponibilite: number;

  nombreProjetsSuivis: number;
  nombreProjetsEnAttente: number;
  nombreProjetsValides: number;
  nombreProjetsRejetes: number;
  nombreProjetsSoutenus: number;

  themes: ThemeResume[];
}
