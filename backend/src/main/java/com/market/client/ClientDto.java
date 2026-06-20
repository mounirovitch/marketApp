package com.market.client;

import java.time.LocalDateTime;

public record ClientDto(
        Long id,
        String nom,
        String prenom,
        String email,
        String telephone,
        String adresse,
        LocalDateTime dateCreation
) {
    public static ClientDto from(Client c) {
        return new ClientDto(
                c.getId(),
                c.getNom(),
                c.getPrenom(),
                c.getEmail(),
                c.getTelephone(),
                c.getAdresse(),
                c.getDateCreation()
        );
    }
}
