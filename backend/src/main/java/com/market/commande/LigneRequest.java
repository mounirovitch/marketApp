package com.market.commande;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record LigneRequest(
        @NotNull(message = "le produit est obligatoire")
        Long produitId,

        @NotNull(message = "la quantité est obligatoire")
        @Positive(message = "la quantité doit être positive")
        Integer quantite
) {
}
