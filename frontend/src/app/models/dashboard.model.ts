export interface ThemeRecent {
  id: number;
  titre: string;
  statut: string;
  etudiantNom: string;
  etudiantPrenom: string;
  encadreurNom: string;
  dateCreation: string;
}

export interface Dashboard {
  nombreEtudiants: number;
  nombreEncadreurs: number;
  nombreThemesTotal: number;
  nombreThemesValides: number;
  nombreThemesEnAttente: number;
  nombreThemesRejetes: number;
  nombreThemesSoutenus: number;
  etudiantsSansTheme: number;
  encadreursSatures: number;
  themesRecents: ThemeRecent[];
}
