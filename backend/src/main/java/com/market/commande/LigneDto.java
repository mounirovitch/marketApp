package com.market.commande;

import java.math.BigDecimal;

public record LigneDto(
        Long ligneId,
        Long produitId,
        String libelleProduit,
        Integer quantite,
        BigDecimal prixUnitaire,
        BigDecimal sousTotal
) {
}
