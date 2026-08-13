export interface Encadreur {
  id?: number;
  nom: string;
  email: string;
  specialite: string;
  disponibilite: number;
  nombreProjetsSuivis?: number;
  dateCreation?: string;
}
