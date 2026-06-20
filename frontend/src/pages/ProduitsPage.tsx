import { api } from '../api/client';
import { useAsync } from '../hooks/useAsync';

const euros = (n: number) =>
  new Intl.NumberFormat('fr-FR', { style: 'currency', currency: 'EUR' }).format(n);

/**
 * Page liste des produits — fournie comme exemple fonctionnel
 * (chargement, gestion erreur, affichage tableau).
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

      {/*
        ───────────────────────────────────────────────────────────────────
        TODO-EXO-F1 : Formulaire de création d'un produit
        Ajouter ici un formulaire (libellé, description, prix, stock, référence)
        qui appelle api.produits.create(...) puis recharge la liste (reload()).
        Gérer l'affichage des erreurs de validation renvoyées par l'API.
        ───────────────────────────────────────────────────────────────────
      */}
    </section>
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
