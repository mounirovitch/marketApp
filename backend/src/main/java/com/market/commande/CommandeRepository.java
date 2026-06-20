package com.market.commande;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface CommandeRepository extends JpaRepository<Commande, Long> {

    // EXO-J2 (corrigé) : commandes d'un client.
    List<Commande> findByClientId(Long clientId);

    // ───────────────────────────────────────────────────────────────────────
    // EXO-J5 (corrigé) : correction du problème N+1
    // Charge commande + client + lignes + produits en une seule requête grâce
    // à JOIN FETCH (distinct pour éviter les doublons dus à la jointure 1->N).
    // ───────────────────────────────────────────────────────────────────────
    @Query("select distinct c from Commande c "
            + "join fetch c.client "
            + "left join fetch c.lignes l "
            + "left join fetch l.produit "
            + "where c.id = :id")
    Optional<Commande> findDetailById(@Param("id") Long id);
}
