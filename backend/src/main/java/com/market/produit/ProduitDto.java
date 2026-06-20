package com.market.produit;

import java.math.BigDecimal;

public record ProduitDto(
        Long id,
        String libelle,
        String description,
        BigDecimal prixUnitaire,
        Integer stock,
        String reference
) {
    public static ProduitDto from(Produit p) {
        return new ProduitDto(
                p.getId(),
                p.getLibelle(),
                p.getDescription(),
                p.getPrixUnitaire(),
                p.getStock(),
                p.getReference()
        );
    }
}
