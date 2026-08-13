export enum StatutTache {
  A_FAIRE = 'A_FAIRE',
  EN_COURS = 'EN_COURS',
  TERMINE = 'TERMINE'
}

export interface Tache {
  id?: number;
  titre: string;
  description?: string;
  statut: StatutTache;
  dateCreation?: string;
  theme?: any; // On peut typer avec Theme si nécessaire, mais on utilise surtout l'id pour la création
}
