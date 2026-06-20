import { useState } from 'react';
import { api } from '../api/client';
import { useAsync } from '../hooks/useAsync';

const euros = (n: number) =>
  new Intl.NumberFormat('fr-FR', { style: 'currency', currency: 'EUR' }).format(n);

/**
 * Page liste des produits + formulaire de création (EXO-F1 corrigé).
 */
export default function ProduitsPage() {
  const { data: produits, loading, error, reload } = useAsync(() => api.produits.list());

  if (loading) return <p>Chargement des produits…</p>;
  if (error) return <ErrorBox message={error} onRetry={reload} />;

  return (
    <section>
      <h2>Produits</h2>
      <table className="table">
        <thead>
          <tr>
            <th>Référence</th>
            <th>Libellé</th>
            <th className="num">Prix</th>
            <th className="num">Stock</th>
          </tr>
        </thead>
        <tbody>
          {produits?.map((p) => (
            <tr key={p.id}>
              <td><code>{p.reference}</code></td>
              <td>{p.libelle}</td>
              <td className="num">{euros(p.prixUnitaire)}</td>
              <td className="num">
                <span className={p.stock === 0 ? 'badge badge-danger' : 'badge'}>{p.stock}</span>
              </td>
            </tr>
          ))}
        </tbody>
      </table>

      <ProduitForm onCreated={reload} />
    </section>
  );
}

/** EXO-F1 (corrigé) : formulaire de création d'un produit. */
function ProduitForm({ onCreated }: { onCreated: () => void }) {
  const [libelle, setLibelle] = useState('');
  const [description, setDescription] = useState('');
  const [prixUnitaire, setPrixUnitaire] = useState('');
  const [stock, setStock] = useState('');
  const [reference, setReference] = useState('');
  const [error, setError] = useState<string | null>(null);
  const [submitting, setSubmitting] = useState(false);

  async function onSubmit(e: React.FormEvent) {
    e.preventDefault();
    setError(null);
    setSubmitting(true);
    try {
      await api.produits.create({
        libelle,
        description: description || null,
        prixUnitaire: Number(prixUnitaire),
        stock: Number(stock),
        reference,
      });
      setLibelle('');
      setDescription('');
      setPrixUnitaire('');
      setStock('');
      setReference('');
      onCreated();
    } catch (err) {
      setError((err as Error).message);
    } finally {
      setSubmitting(false);
    }
  }

  return (
    <form className="form" onSubmit={onSubmit}>
      <h3>Ajouter un produit</h3>
      <div className="form-grid">
        <label>
          Référence
          <input value={reference} onChange={(e) => setReference(e.target.value)} required />
        </label>
        <label>
          Libellé
          <input value={libelle} onChange={(e) => setLibelle(e.target.value)} required />
        </label>
        <label className="full">
          Description
          <input value={description} onChange={(e) => setDescription(e.target.value)} />
        </label>
        <label>
          Prix unitaire (€)
          <input
            type="number"
            step="0.01"
            min="0"
            value={prixUnitaire}
            onChange={(e) => setPrixUnitaire(e.target.value)}
            required
          />
        </label>
        <label>
          Stock
          <input
            type="number"
            min="0"
            value={stock}
            onChange={(e) => setStock(e.target.value)}
            required
          />
        </label>
      </div>
      {error && <p className="errorbox">{error}</p>}
      <button type="submit" disabled={submitting}>
        {submitting ? 'Création…' : 'Créer le produit'}
      </button>
    </form>
  );
}

function ErrorBox({ message, onRetry }: { message: string; onRetry: () => void }) {
  return (
    <div className="errorbox">
      <p>Une erreur est survenue : {message}</p>
      <button onClick={onRetry}>Réessayer</button>
    </div>
  );
}
