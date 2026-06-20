import { api } from '../api/client';
import { useAsync } from '../hooks/useAsync';

/**
 * Page liste des clients — exemple fonctionnel.
 */
export default function ClientsPage() {
  const { data: clients, loading, error, reload } = useAsync(() => api.clients.list());

  if (loading) return <p>Chargement des clients…</p>;
  if (error)
    return (
      <div className="errorbox">
        <p>Une erreur est survenue : {error}</p>
        <button onClick={reload}>Réessayer</button>
      </div>
    );

  return (
    <section>
      <h2>Clients</h2>
      <table className="table">
        <thead>
          <tr>
            <th>Nom</th>
            <th>Prénom</th>
            <th>Email</th>
            <th>Téléphone</th>
          </tr>
        </thead>
        <tbody>
          {clients?.map((c) => (
            <tr key={c.id}>
              <td>{c.nom}</td>
              <td>{c.prenom}</td>
              <td>{c.email}</td>
              <td>{c.telephone ?? '—'}</td>
            </tr>
          ))}
        </tbody>
      </table>
    </section>
  );
}
