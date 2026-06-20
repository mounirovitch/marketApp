# Market App — Projet de test technique

Application « blanche » servant de support pour des **tests techniques**
(full-stack ou ciblés backend/frontend).

- **Backend** : Java 21 + Spring Boot 3 + Spring Data JPA + base H2 en mémoire
- **Frontend** : React 18 + Vite + TypeScript
- **Domaine** : gestion de **produits**, **clients** et **commandes** (avec lignes de commande)

Le projet est **fonctionnel dès le départ** (lecture des données, données de
démo préchargées). Certaines fonctionnalités sont volontairement **incomplètes
ou buggées** : ce sont les exercices à réaliser par les candidats, repérables
dans le code par les marqueurs `TODO-EXO-*`.

> Le détail des exercices se trouve dans [`docs/ENONCE.md`](docs/ENONCE.md).

---

## Prérequis

| Outil    | Version conseillée |
|----------|--------------------|
| Java JDK | 21                 |
| Maven    | 3.9+ (ou utilisez votre IDE) |
| Node.js  | 20+                |
| npm      | 10+                |

---

## Démarrer le backend

```bash
cd backend
./mvnw spring-boot:run     # Windows : mvnw.cmd spring-boot:run
```

> Le projet inclut un **Maven Wrapper** (`mvnw`) : pas besoin d'installer Maven.
> Si vous préférez votre Maven global, `mvn spring-boot:run` fonctionne aussi.

L'API démarre sur <http://localhost:8080>.

- Console H2 : <http://localhost:8080/h2-console>
  (JDBC URL : `jdbc:h2:mem:marketdb`, utilisateur `sa`, mot de passe vide)
- Les données de démonstration sont chargées automatiquement
  (`backend/src/main/resources/data.sql`).

### Principaux endpoints

| Méthode | URL                              | Description                         |
|---------|----------------------------------|-------------------------------------|
| GET     | `/api/produits`                  | Liste des produits                  |
| POST    | `/api/produits`                  | Créer un produit                    |
| GET     | `/api/produits/{id}`             | Détail d'un produit                 |
| GET     | `/api/produits/top-vendus`       | Top produits vendus *(exercice J3)* |
| GET     | `/api/clients`                   | Liste des clients                   |
| POST    | `/api/clients`                   | Créer un client                     |
| GET     | `/api/commandes`                 | Liste des commandes (résumé)        |
| GET     | `/api/commandes/{id}`            | Détail d'une commande (jointures)   |
| POST    | `/api/commandes`                 | Créer une commande *(exercice J1)*  |
| PATCH   | `/api/commandes/{id}/statut`     | Changer le statut *(exercice J4)*   |

---

## Démarrer le frontend

```bash
cd frontend
npm install
npm run dev
```

L'application est servie sur <http://localhost:5173> et appelle l'API sur
`http://localhost:8080` par défaut (configurable via `VITE_API_URL`, voir
`frontend/.env.example`).

---

## Lancer les tests (backend)

```bash
cd backend
./mvnw test
```

Le projet fournit une base de tests (`MarketApplicationTests`, `ProduitApiTest`)
servant de modèle ; les candidats sont encouragés à en ajouter.

---

## Structure du projet

```
marketApp/
├── backend/                 # API Spring Boot (Java 21)
│   └── src/main/java/com/market
│       ├── client/          # Entité Client + CRUD (référence "propre")
│       ├── produit/         # Entité Produit + CRUD
│       ├── commande/        # Commandes + lignes (jointures)
│       └── common/          # Exceptions, configuration web (CORS)
├── frontend/                # SPA React + Vite + TypeScript
│   └── src
│       ├── api/             # Client HTTP
│       ├── hooks/           # Hooks utilitaires
│       └── pages/           # Produits / Clients / Commandes
└── docs/
    └── ENONCE.md            # Énoncé des exercices pour les candidats
```

---

## Pour les examinateurs

- Les exercices sont marqués `TODO-EXO-<code>` dans le code et décrits dans
  [`docs/ENONCE.md`](docs/ENONCE.md).
- Recherchez `TODO-EXO` dans le dépôt pour localiser tous les points à traiter :

```bash
grep -rn "TODO-EXO" backend/src frontend/src
```
