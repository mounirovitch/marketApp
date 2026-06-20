package com.market.produit;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

import java.math.BigDecimal;

public record ProduitRequest(
        @NotBlank(message = "le libellé est obligatoire")
        String libelle,

        String description,

        @NotNull(message = "le prix est obligatoire")
        @DecimalMin(value = "0.0", inclusive = false, message = "le prix doit être positif")
        BigDecimal prixUnitaire,

        @NotNull(message = "le stock est obligatoire")
        @PositiveOrZero(message = "le stock ne peut pas être négatif")
        Integer stock,

        @NotBlank(message = "la référence est obligatoire")
        String reference
) {
}
