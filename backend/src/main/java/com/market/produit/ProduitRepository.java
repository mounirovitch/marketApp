package com.market.produit;

import org.springframework.data.jpa.repository.JpaRepository;

public interface ProduitRepository extends JpaRepository<Produit, Long> {

    boolean existsByReference(String reference);

    // ───────────────────────────────────────────────────────────────────────
    // TODO-EXO-J3 : Top des produits les plus vendus
    // Écrire une requête (JPQL ou native) qui retourne les produits triés par
    // somme des quantités vendues (table ligne_commande), en se limitant au
    // top N. Vous pouvez créer une projection (interface ou record) pour le
    // résultat. Cette requête est appelée par ProduitService.topVendus().
    // ───────────────────────────────────────────────────────────────────────
}
