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
 * Page liste des commandes (résumé) + affichage du détail au clic.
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

      {/*
        ───────────────────────────────────────────────────────────────────
        TODO-EXO-F2 : Création d'une commande
        Ajouter un formulaire permettant de choisir un client et d'ajouter
        des lignes (produit + quantité), puis d'envoyer la commande
        (POST /api/commandes). Cet endpoint dépend de TODO-EXO-J1 côté backend.
        ───────────────────────────────────────────────────────────────────
      */}
    </section>
  );
}
