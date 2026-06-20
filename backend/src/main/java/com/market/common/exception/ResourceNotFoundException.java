package com.market.common.exception;

/**
 * Levée quand une entité demandée n'existe pas (ex: client introuvable).
 */
public class ResourceNotFoundException extends RuntimeException {

    public ResourceNotFoundException(String message) {
        super(message);
    }

    public static ResourceNotFoundException of(String entite, Long id) {
        return new ResourceNotFoundException(entite + " introuvable pour l'id " + id);
    }
}
