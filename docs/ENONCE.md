# Énoncé des exercices — Market App

Ce document décrit les exercices à réaliser. Chaque exercice correspond à un
marqueur `TODO-EXO-<code>` présent dans le code source.

Pour tous les localiser :

```bash
grep -rn "TODO-EXO" backend/src frontend/src
```

## Consignes générales

- Respectez l'architecture existante (`controller` → `service` → `repository`)
  et les conventions de nommage du projet.
- Le module **`client`** est fourni comme **référence « propre »** : inspirez-vous-en.
- Privilégiez un code lisible, testé si possible, et des messages d'erreur clairs.
- Vous pouvez ajouter des classes (DTO, projections, tests…) si nécessaire.
- Inutile de tout faire : traitez les exercices dans l'ordre qui vous convient et
  indiquez ce que vous n'avez pas eu le temps de terminer.

## Comment vérifier votre travail

- Backend : relancez `mvn spring-boot:run` et testez avec `curl`, Postman, la
  console H2 (<http://localhost:8080/h2-console>) ou le frontend.
- Frontend : `npm run dev` puis testez dans le navigateur.

---

# Partie Backend

## EXO-B4 — Gestion centralisée des erreurs *(★ fondamental)*

**Constat** : aujourd'hui, demander une ressource inexistante
(`GET /api/produits/999`) renvoie une **erreur 500**, alors qu'on attend un
**404**. De même, une violation de règle métier devrait renvoyer un code adapté.

**À faire** : créer un gestionnaire d'exceptions global
(`@RestControllerAdvice`) dans `com.market.common.web` qui traduit :

| Exception                    | Code HTTP attendu | Réponse                              |
|------------------------------|-------------------|--------------------------------------|
| `ResourceNotFoundException`  | `404 Not Found`   | message d'erreur                     |
| `BusinessException`          | `409 Conflict`    | message d'erreur                     |
| `MethodArgumentNotValidException` (validation) | `400 Bad Request` | liste des champs en erreur |

Proposez un format de réponse d'erreur homogène (par ex. un record
`ApiError(int status, String message, ...)`).

**Critères d'acceptation**
- `GET /api/produits/999` → `404`.
- Création d'un client avec un email déjà existant → `409`.
- Donnée invalide → `400` avec le détail des champs fautifs.

---

## EXO-D2 — Appliquer la validation à la création de produit *(★ facile)*

**Fichier** : `produit/ProduitController.java` (méthode `create`).

**Constat** : on peut créer un produit avec un libellé vide ou un prix négatif :
le `@Valid` est manquant sur le `@RequestBody`.

**À faire** : ajouter `@Valid` pour que les contraintes de `ProduitRequest`
soient appliquées. Vérifier que l'API renvoie bien une erreur `400` (idéalement
au format défini en **EXO-B4**).

**Critères d'acceptation**
- `POST /api/produits` avec `libelle` vide ou `prixUnitaire <= 0` → `400`
  (et non plus `201`).

---

## EXO-B5 — Pagination & tri des produits *(★★ intermédiaire)*

**Fichiers** : `produit/ProduitController.java`, `produit/ProduitService.java`.

**Constat** : `GET /api/produits` retourne **tous** les produits d'un coup.

**À faire** : transformer cet endpoint pour qu'il accepte un `Pageable` (params
`page`, `size`, `sort`) et retourne une `Page<ProduitDto>`.

**Critères d'acceptation**
- `GET /api/produits?page=0&size=2&sort=prixUnitaire,desc` renvoie une page de
  2 éléments triés, avec les métadonnées de pagination (total, nombre de pages…).

---

## EXO-J1 — Création d'une commande *(★★★ avancé)*

**Fichiers** : `commande/CommandeService.java` (`create`), exposé par
`commande/CommandeController.java` (`POST /api/commandes`).

**À faire** : implémenter la création complète d'une commande à partir de
`CreateCommandeRequest` :
1. Charger le client (404 si introuvable).
2. Pour chaque ligne : charger le produit (404 si introuvable), **vérifier le
   stock disponible** (`BusinessException` si insuffisant), **décrémenter le
   stock**, et **historiser le prix unitaire** du produit au moment de la commande.
3. Calculer le **montant total** (la méthode `recalculerMontant` est fournie).
4. Sauvegarder et retourner le détail de la commande.

**Critères d'acceptation**
- `POST /api/commandes` avec un client et des lignes valides → `201` + le détail.
- Stock insuffisant → erreur métier (`409` une fois **EXO-B4** fait).
- Le stock des produits est bien décrémenté après la commande.

---

## EXO-J2 — Lister les commandes d'un client *(★★ intermédiaire)*

**Fichiers** : `client/ClientController.java`, `commande/CommandeRepository.java`
(méthode `findByClientId` déjà présente), `commande/CommandeService.java`
(méthode `findByClientId` déjà présente).

**À faire** : exposer `GET /api/clients/{id}/commandes` qui retourne la liste
(résumé) des commandes du client. Gérer le cas client introuvable.

**Critères d'acceptation**
- `GET /api/clients/1/commandes` → liste des commandes du client 1.
- `GET /api/clients/999/commandes` → `404`.

---

## EXO-J3 — Top des produits les plus vendus *(★★★ avancé)*

**Fichiers** : `produit/ProduitRepository.java`, `produit/ProduitService.java`
(`topVendus`), exposé par `produit/ProduitController.java`
(`GET /api/produits/top-vendus?limite=N`).

**À faire** : écrire une requête (JPQL ou native) qui agrège la **somme des
quantités vendues** par produit (table `ligne_commande`), triée par ordre
décroissant et limitée au top `N`. Une projection (interface ou record) est
recommandée.

**Critères d'acceptation**
- `GET /api/produits/top-vendus?limite=3` → les 3 produits les plus vendus,
  du plus vendu au moins vendu.

---

## EXO-J4 — Changement de statut & règles de transition *(★★★ avancé)*

**Fichiers** : `commande/CommandeService.java` (`changerStatut`), exposé par
`commande/CommandeController.java` (`PATCH /api/commandes/{id}/statut`).

**À faire** : implémenter le changement de statut en n'autorisant que les
transitions valides :

```
EN_ATTENTE -> VALIDEE | ANNULEE
VALIDEE    -> EXPEDIEE | ANNULEE
EXPEDIEE   -> (aucune)
ANNULEE    -> (aucune)
```

Une transition interdite doit lever une `BusinessException`.
**Bonus** : si la commande passe à `ANNULEE`, réincrémenter le stock des produits.

**Critères d'acceptation**
- `PATCH /api/commandes/1/statut` `{ "statut": "EXPEDIEE" }` sur une commande
  `VALIDEE` → succès.
- Une transition interdite (ex. `EXPEDIEE` → `EN_ATTENTE`) → erreur métier.

---

## EXO-J5 — Corriger le problème N+1 *(★★★ avancé)*

**Fichiers** : `commande/CommandeRepository.java`,
`commande/CommandeService.java` (`findDetailById`).

**Constat** : afficher le détail d'une commande déclenche **une requête SQL par
ligne** (chargement LAZY des produits) — visible dans les logs SQL
(`spring.jpa.show-sql=true`).

**À faire** : ajouter au repository une méthode utilisant `JOIN FETCH` (ou
`@EntityGraph`) pour charger commande + lignes + produits en **une seule
requête**, et l'utiliser dans `findDetailById`.

**Critères d'acceptation**
- `GET /api/commandes/1` ne produit plus qu'une requête (ou un nombre constant)
  au lieu d'une requête par ligne.

---

# Partie Frontend

## EXO-F1 — Formulaire de création de produit *(★★ intermédiaire)*

**Fichier** : `frontend/src/pages/ProduitsPage.tsx`.

**À faire** : ajouter un formulaire (libellé, description, prix, stock,
référence) qui appelle `api.produits.create(...)` puis recharge la liste
(`reload()`). Afficher les erreurs renvoyées par l'API (cf. **EXO-D2 / EXO-B4**).

**Critères d'acceptation**
- Création réussie → le nouveau produit apparaît dans la liste.
- Données invalides → message d'erreur affiché à l'utilisateur.

---

## EXO-F2 — Création d'une commande *(★★★ avancé)*

**Fichier** : `frontend/src/pages/CommandesPage.tsx`.

**À faire** : ajouter un formulaire permettant de choisir un client et
d'ajouter une ou plusieurs lignes (produit + quantité), puis d'envoyer la
commande (`POST /api/commandes`).

> Cet exercice dépend de **EXO-J1** côté backend.

**Critères d'acceptation**
- Soumission d'une commande valide → la commande apparaît dans la liste.
- Les erreurs (stock insuffisant, validation) sont affichées clairement.

---

## Récapitulatif

| Code | Domaine  | Sujet                                 | Difficulté |
|------|----------|---------------------------------------|------------|
| B4   | Backend  | Gestion centralisée des erreurs       | ★          |
| D2   | Backend  | Validation création produit (`@Valid`)| ★          |
| B5   | Backend  | Pagination & tri des produits         | ★★         |
| J1   | Backend  | Création d'une commande               | ★★★        |
| J2   | Backend  | Commandes d'un client                 | ★★         |
| J3   | Backend  | Top produits vendus                   | ★★★        |
| J4   | Backend  | Statut & transitions                  | ★★★        |
| J5   | Backend  | Correction du N+1                     | ★★★        |
| F1   | Frontend | Formulaire création produit           | ★★         |
| F2   | Frontend | Création d'une commande               | ★★★        |
