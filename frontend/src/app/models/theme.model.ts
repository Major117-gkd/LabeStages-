import { Etudiant } from './etudiant.model';
import { Encadreur } from './encadreur.model';

export type StatutTheme = 'EN_ATTENTE' | 'VALIDE' | 'REJETE' | 'SOUTENU';

export interface Theme {
  id?: number;
  titre: string;
  description: string;
  domaine: string;
  statut: StatutTheme;
  etudiant: Etudiant | { id: number };
  encadreur: Encadreur | { id: number };
  dateCreation?: string;
  rapportPath?: string;
}
