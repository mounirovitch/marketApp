package com.market.commande;

import jakarta.validation.constraints.NotNull;

public record ChangeStatutRequest(
        @NotNull(message = "le statut est obligatoire")
        StatutCommande statut
) {
}
