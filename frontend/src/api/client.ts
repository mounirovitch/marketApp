import type {
  Client,
  CommandeDetail,
  CommandeResume,
  CreateCommandePayload,
  Page,
  Produit,
} from '../types';

const API_URL = import.meta.env.VITE_API_URL ?? 'http://localhost:8080';

/**
 * Erreur HTTP enrichie (status + message renvoye par l'API si disponible).
 */
export class ApiError extends Error {
  status: number;
  constructor(status: number, message: string) {
    super(message);
    this.status = status;
  }
}

async function request<T>(path: string, options?: RequestInit): Promise<T> {
  const res = await fetch(`${API_URL}${path}`, {
    headers: { 'Content-Type': 'application/json' },
    ...options,
  });

  if (!res.ok) {
    let message = `Erreur ${res.status}`;
    try {
      const body = await res.json();
      message = body.message ?? body.error ?? message;
    } catch {
      // corps non JSON : on garde le message par defaut
    }
    throw new ApiError(res.status, message);
  }

  // 204 No Content
  if (res.status === 204) {
    return undefined as T;
  }
  return res.json() as Promise<T>;
}

export const api = {
  produits: {
    // EXO-B5 (corrigé) : l'API renvoie une page ; on récupère le contenu.
    list: async () => {
      const page = await request<Page<Produit>>('/api/produits?size=100&sort=libelle,asc');
      return page.content;
    },
    get: (id: number) => request<Produit>(`/api/produits/${id}`),
    // Utilisé par EXO-F1 (formulaire de création de produit)
    create: (payload: Omit<Produit, 'id'>) =>
      request<Produit>('/api/produits', {
        method: 'POST',
        body: JSON.stringify(payload),
      }),
  },
  clients: {
    list: () => request<Client[]>('/api/clients'),
  },
  commandes: {
    list: () => request<CommandeResume[]>('/api/commandes'),
    get: (id: number) => request<CommandeDetail>(`/api/commandes/${id}`),
    // Utilisé par EXO-F2 (création d'une commande)
    create: (payload: CreateCommandePayload) =>
      request<CommandeDetail>('/api/commandes', {
        method: 'POST',
        body: JSON.stringify(payload),
      }),
  },
};
