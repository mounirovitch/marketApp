package com.market.commande;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CommandeRepository extends JpaRepository<Commande, Long> {

    // ───────────────────────────────────────────────────────────────────────
    // TODO-EXO-J2 : Commandes d'un client
    // Cette méthode dérivée fonctionne, MAIS elle déclenche un problème N+1
    // lors du mapping des lignes (cf. TODO-EXO-J5).
    // ───────────────────────────────────────────────────────────────────────
    List<Commande> findByClientId(Long clientId);

    // ───────────────────────────────────────────────────────────────────────
    // TODO-EXO-J5 : Corriger le problème N+1
    // Le mapping d'une commande vers son DTO détaillé charge les lignes et les
    // produits en LAZY → une requête SQL par ligne. Ajouter ici une méthode
    // utilisant JOIN FETCH (ou @EntityGraph) pour charger commande + lignes +
    // produit en une seule requête, puis l'utiliser dans CommandeService.
    //
    // Exemple de signature attendue :
    //   Optional<Commande> findDetailById(Long id);
    // ───────────────────────────────────────────────────────────────────────
}
