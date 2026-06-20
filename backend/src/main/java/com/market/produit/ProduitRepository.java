package com.market.produit;

import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface ProduitRepository extends JpaRepository<Produit, Long> {

    boolean existsByReference(String reference);

    // EXO-J3 (corrigé) : produits triés par somme des quantités vendues.
    // Le top N est obtenu en passant un Pageable (PageRequest.of(0, limite)).
    @Query("select l.produit from LigneCommande l "
            + "group by l.produit "
            + "order by sum(l.quantite) desc")
    List<Produit> findTopVendus(Pageable pageable);
}
