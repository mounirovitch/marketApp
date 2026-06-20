import type {
  Client,
  CommandeDetail,
  CommandeResume,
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
    list: () => request<Produit[]>('/api/produits'),
    get: (id: number) => request<Produit>(`/api/produits/${id}`),
    // Utilise pour TODO-EXO-F1 (formulaire de creation de produit)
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
  },
};
