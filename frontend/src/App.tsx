import { NavLink, Navigate, Route, Routes } from 'react-router-dom';
import ProduitsPage from './pages/ProduitsPage';
import ClientsPage from './pages/ClientsPage';
import CommandesPage from './pages/CommandesPage';

export default function App() {
  return (
    <div className="app">
      <header className="topbar">
        <h1>Market App</h1>
        <nav>
          <NavLink to="/produits">Produits</NavLink>
          <NavLink to="/clients">Clients</NavLink>
          <NavLink to="/commandes">Commandes</NavLink>
        </nav>
      </header>

      <main className="content">
        <Routes>
          <Route path="/" element={<Navigate to="/produits" replace />} />
          <Route path="/produits" element={<ProduitsPage />} />
          <Route path="/clients" element={<ClientsPage />} />
          <Route path="/commandes" element={<CommandesPage />} />
          <Route path="*" element={<p>Page introuvable.</p>} />
        </Routes>
      </main>
    </div>
  );
}
