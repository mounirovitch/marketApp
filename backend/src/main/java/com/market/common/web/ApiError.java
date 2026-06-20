package com.market.common.web;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Format de reponse d'erreur homogene pour toute l'API (cf. EXO-B4).
 */
public record ApiError(
        LocalDateTime timestamp,
        int status,
        String error,
        String message,
        List<FieldError> fieldErrors
) {
    public record FieldError(String field, String message) {
    }

    public static ApiError of(int status, String error, String message) {
        return new ApiError(LocalDateTime.now(), status, error, message, List.of());
    }

    public static ApiError of(int status, String error, String message, List<FieldError> fieldErrors) {
        return new ApiError(LocalDateTime.now(), status, error, message, fieldErrors);
    }
}
