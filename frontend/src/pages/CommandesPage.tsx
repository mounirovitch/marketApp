import { useState } from 'react';
import { api } from '../api/client';
import { useAsync } from '../hooks/useAsync';
import type { CommandeDetail, StatutCommande } from '../types';

const euros = (n: number) =>
  new Intl.NumberFormat('fr-FR', { style: 'currency', currency: 'EUR' }).format(n);

const formatDate = (iso: string) =>
  new Date(iso).toLocaleDateString('fr-FR', { day: '2-digit', month: '2-digit', year: 'numeric' });

const statutLabel: Record<StatutCommande, string> = {
  EN_ATTENTE: 'En attente',
  VALIDEE: 'Validée',
  EXPEDIEE: 'Expédiée',
  ANNULEE: 'Annulée',
};

/**
 * Page liste des commandes (résumé) + détail au clic + création (EXO-F2 corrigé).
 */
export default function CommandesPage() {
  const { data: commandes, loading, error, reload } = useAsync(() => api.commandes.list());
  const [detail, setDetail] = useState<CommandeDetail | null>(null);
  const [detailError, setDetailError] = useState<string | null>(null);

  async function ouvrirDetail(id: number) {
    setDetailError(null);
    setDetail(null);
    try {
      setDetail(await api.commandes.get(id));
    } catch (e) {
      setDetailError((e as Error).message);
    }
  }

  if (loading) return <p>Chargement des commandes…</p>;
  if (error)
    return (
      <div className="errorbox">
        <p>Une erreur est survenue : {error}</p>
        <button onClick={reload}>Réessayer</button>
      </div>
    );

  return (
    <section>
      <h2>Commandes</h2>
      <table className="table">
        <thead>
          <tr>
            <th>#</th>
            <th>Client</th>
            <th>Date</th>
            <th>Statut</th>
            <th className="num">Montant</th>
            <th className="num">Lignes</th>
            <th></th>
          </tr>
        </thead>
        <tbody>
          {commandes?.map((c) => (
            <tr key={c.id}>
              <td>{c.id}</td>
              <td>{c.clientNomComplet}</td>
              <td>{formatDate(c.dateCommande)}</td>
              <td>
                <span className={`badge statut-${c.statut.toLowerCase()}`}>
                  {statutLabel[c.statut]}
                </span>
              </td>
              <td className="num">{euros(c.montantTotal)}</td>
              <td className="num">{c.nombreLignes}</td>
              <td>
                <button onClick={() => ouvrirDetail(c.id)}>Détail</button>
              </td>
            </tr>
          ))}
        </tbody>
      </table>

      {detailError && <p className="errorbox">Détail indisponible : {detailError}</p>}

      {detail && (
        <div className="detail">
          <h3>Commande #{detail.id} — {detail.clientNomComplet}</h3>
          <table className="table">
            <thead>
              <tr>
                <th>Produit</th>
                <th className="num">Quantité</th>
                <th className="num">Prix unitaire</th>
                <th className="num">Sous-total</th>
              </tr>
            </thead>
            <tbody>
              {detail.lignes.map((l) => (
                <tr key={l.ligneId}>
                  <td>{l.libelleProduit}</td>
                  <td className="num">{l.quantite}</td>
                  <td className="num">{euros(l.prixUnitaire)}</td>
                  <td className="num">{euros(l.sousTotal)}</td>
                </tr>
              ))}
            </tbody>
            <tfoot>
              <tr>
                <td colSpan={3} className="num"><strong>Total</strong></td>
                <td className="num"><strong>{euros(detail.montantTotal)}</strong></td>
              </tr>
            </tfoot>
          </table>
        </div>
      )}

      <CommandeForm onCreated={reload} />
    </section>
  );
}

interface LigneSaisie {
  produitId: string;
  quantite: string;
}

/** EXO-F2 (corrigé) : formulaire de création d'une commande. */
function CommandeForm({ onCreated }: { onCreated: () => void }) {
  const { data: clients } = useAsync(() => api.clients.list());
  const { data: produits } = useAsync(() => api.produits.list());

  const [clientId, setClientId] = useState('');
  const [lignes, setLignes] = useState<LigneSaisie[]>([{ produitId: '', quantite: '1' }]);
  const [error, setError] = useState<string | null>(null);
  const [submitting, setSubmitting] = useState(false);

  function majLigne(index: number, champ: keyof LigneSaisie, valeur: string) {
    setLignes((prev) => prev.map((l, i) => (i === index ? { ...l, [champ]: valeur } : l)));
  }

  function ajouterLigne() {
    setLignes((prev) => [...prev, { produitId: '', quantite: '1' }]);
  }

  function supprimerLigne(index: number) {
    setLignes((prev) => prev.filter((_, i) => i !== index));
  }

  async function onSubmit(e: React.FormEvent) {
    e.preventDefault();
    setError(null);
    setSubmitting(true);
    try {
      await api.commandes.create({
        clientId: Number(clientId),
        lignes: lignes
          .filter((l) => l.produitId)
          .map((l) => ({ produitId: Number(l.produitId), quantite: Number(l.quantite) })),
      });
      setClientId('');
      setLignes([{ produitId: '', quantite: '1' }]);
      onCreated();
    } catch (err) {
      setError((err as Error).message);
    } finally {
      setSubmitting(false);
    }
  }

  return (
    <form className="form" onSubmit={onSubmit}>
      <h3>Nouvelle commande</h3>
      <label>
        Client
        <select value={clientId} onChange={(e) => setClientId(e.target.value)} required>
          <option value="">— choisir un client —</option>
          {clients?.map((c) => (
            <option key={c.id} value={c.id}>
              {c.nom} {c.prenom}
            </option>
          ))}
        </select>
      </label>

      <div className="lignes">
        {lignes.map((ligne, index) => (
          <div className="ligne-row" key={index}>
            <select
              value={ligne.produitId}
              onChange={(e) => majLigne(index, 'produitId', e.target.value)}
              required
            >
              <option value="">— produit —</option>
              {produits?.map((p) => (
                <option key={p.id} value={p.id}>
                  {p.libelle} ({euros(p.prixUnitaire)}, stock {p.stock})
                </option>
              ))}
            </select>
            <input
              type="number"
              min="1"
              value={ligne.quantite}
              onChange={(e) => majLigne(index, 'quantite', e.target.value)}
              required
            />
            {lignes.length > 1 && (
              <button type="button" onClick={() => supprimerLigne(index)}>
                Retirer
              </button>
            )}
          </div>
        ))}
      </div>

      <button type="button" onClick={ajouterLigne}>+ Ajouter une ligne</button>

      {error && <p className="errorbox">{error}</p>}

      <div>
        <button type="submit" disabled={submitting}>
          {submitting ? 'Envoi…' : 'Créer la commande'}
        </button>
      </div>
    </form>
  );
}
