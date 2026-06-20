-- ════════════════════════════════════════════════════════════════════════════
-- Jeu de donnees de demonstration (charge automatiquement au demarrage).
-- Schema genere par Hibernate (ddl-auto=create-drop), donnees injectees ensuite.
-- ════════════════════════════════════════════════════════════════════════════

-- ── Clients ──────────────────────────────────────────────────────────────────
INSERT INTO client (id, nom, prenom, email, telephone, adresse, date_creation) VALUES
 (1, 'Dupont',  'Marie',  'marie.dupont@example.com',   '0601020304', '12 rue des Lilas, Paris',     TIMESTAMP '2026-01-10 09:30:00'),
 (2, 'Martin',  'Paul',   'paul.martin@example.com',    '0611223344', '5 avenue Victor Hugo, Lyon',  TIMESTAMP '2026-02-15 14:05:00'),
 (3, 'Bernard', 'Sophie', 'sophie.bernard@example.com', NULL,         NULL,                          TIMESTAMP '2026-03-01 11:00:00');

-- ── Produits ─────────────────────────────────────────────────────────────────
INSERT INTO produit (id, libelle, description, prix_unitaire, stock, reference) VALUES
 (1, 'Cafe Arabica 1kg',   'Cafe en grains, torrefaction artisanale', 12.50, 100, 'CAFE-001'),
 (2, 'The vert bio 250g',  'The vert sencha issu de l''agriculture bio', 8.90,  60, 'THE-002'),
 (3, 'Chocolat noir 70%',  'Tablette de chocolat noir 100g',           4.20, 200, 'CHO-003'),
 (4, 'Miel de fleurs 500g','Miel toutes fleurs recolte en France',     9.75,  40, 'MIE-004'),
 (5, 'Confiture fraise',   'Confiture extra de fraises 370g',          5.50,   0, 'CON-005');

-- ── Commandes ────────────────────────────────────────────────────────────────
INSERT INTO commande (id, client_id, date_commande, statut, montant_total) VALUES
 (1, 1, TIMESTAMP '2026-04-02 10:15:00', 'VALIDEE',    46.00),
 (2, 1, TIMESTAMP '2026-04-20 16:40:00', 'EN_ATTENTE',  8.90),
 (3, 2, TIMESTAMP '2026-05-05 08:25:00', 'EXPEDIEE',   41.75);

-- ── Lignes de commande (prix historise au moment de la commande) ─────────────
INSERT INTO ligne_commande (id, commande_id, produit_id, quantite, prix_unitaire) VALUES
 (1, 1, 1, 2, 12.50),
 (2, 1, 3, 5,  4.20),
 (3, 2, 2, 1,  8.90),
 (4, 3, 4, 3,  9.75),
 (5, 3, 1, 1, 12.50);

-- ── Realignement des compteurs d'identite (H2) ───────────────────────────────
ALTER TABLE client          ALTER COLUMN id RESTART WITH 4;
ALTER TABLE produit         ALTER COLUMN id RESTART WITH 6;
ALTER TABLE commande        ALTER COLUMN id RESTART WITH 4;
ALTER TABLE ligne_commande  ALTER COLUMN id RESTART WITH 6;
