package com.fleet.adapters.web.response;

import java.time.Instant;

/**
 * Response padrão para erros.
 */
public record ErrorResponse(
    String message,
    String code,
    Instant timestamp,
    String correlationId
) {
    public static ErrorResponse of(String message, String code, String correlationId) {
        return new ErrorResponse(message, code, Instant.now(), correlationId);
    }
}
