export type StatutTheme = 'EN_ATTENTE' | 'VALIDE' | 'REJETE' | 'SOUTENU';

const STATUT_LABELS: Record<StatutTheme, string> = {
  EN_ATTENTE: 'En attente',
  VALIDE: 'Validé',
  REJETE: 'Rejeté',
  SOUTENU: 'Soutenu'
};

export function libelleStatut(statut: StatutTheme | string): string {
  return STATUT_LABELS[statut as StatutTheme] || statut;
}

export const STATUTS: StatutTheme[] = ['EN_ATTENTE', 'VALIDE', 'REJETE', 'SOUTENU'];
