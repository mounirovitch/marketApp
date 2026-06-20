package com.market.client;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

/**
 * Données reçues en entrée pour créer ou mettre à jour un client.
 * Porte les règles de validation (utilisées via @Valid dans le controller).
 */
public record ClientRequest(
        @NotBlank(message = "le nom est obligatoire")
        String nom,

        @NotBlank(message = "le prénom est obligatoire")
        String prenom,

        @NotBlank(message = "l'email est obligatoire")
        @Email(message = "email invalide")
        String email,

        String telephone,
        String adresse
) {
}
