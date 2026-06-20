export interface Produit {
  id: number;
  libelle: string;
  description: string | null;
  prixUnitaire: number;
  stock: number;
  reference: string;
}

export interface Client {
  id: number;
  nom: string;
  prenom: string;
  email: string;
  telephone: string | null;
  adresse: string | null;
  dateCreation: string;
}

export type StatutCommande = 'EN_ATTENTE' | 'VALIDEE' | 'EXPEDIEE' | 'ANNULEE';

export interface CommandeResume {
  id: number;
  clientId: number;
  clientNomComplet: string;
  dateCommande: string;
  statut: StatutCommande;
  montantTotal: number;
  nombreLignes: number;
}

export interface LigneCommande {
  ligneId: number;
  produitId: number;
  libelleProduit: string;
  quantite: number;
  prixUnitaire: number;
  sousTotal: number;
}

export interface CommandeDetail {
  id: number;
  clientId: number;
  clientNomComplet: string;
  dateCommande: string;
  statut: StatutCommande;
  montantTotal: number;
  lignes: LigneCommande[];
}

/** Réponse paginée Spring Data (cf. EXO-B5). */
export interface Page<T> {
  content: T[];
  totalElements: number;
  totalPages: number;
  number: number;
  size: number;
}

export interface CreateCommandePayload {
  clientId: number;
  lignes: { produitId: number; quantite: number }[];
}
