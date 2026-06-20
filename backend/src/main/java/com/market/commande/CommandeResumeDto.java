package com.market.commande;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Vue "résumé" d'une commande (pour les listes).
 */
public record CommandeResumeDto(
        Long id,
        Long clientId,
        String clientNomComplet,
        LocalDateTime dateCommande,
        StatutCommande statut,
        BigDecimal montantTotal,
        int nombreLignes
) {
}
