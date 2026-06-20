package com.market.commande;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Vue détaillée d'une commande : client + lignes + produits (jointures).
 */
public record CommandeDetailDto(
        Long id,
        Long clientId,
        String clientNomComplet,
        LocalDateTime dateCommande,
        StatutCommande statut,
        BigDecimal montantTotal,
        List<LigneDto> lignes
) {
}
