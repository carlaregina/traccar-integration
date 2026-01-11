package com.fleet.application.dto;

import java.time.Instant;

/**
 * Query para buscar posições do banco de dados.
 */
public record GetPositionsQuery(long deviceId, Instant from, Instant to) {

    public GetPositionsQuery {
        if (deviceId <= 0) {
            throw new IllegalArgumentException("deviceId must be positive");
        }
        if (from == null) {
            throw new IllegalArgumentException("from is required");
        }
        if (to == null) {
            throw new IllegalArgumentException("to is required");
        }
        if (from.isAfter(to)) {
            throw new IllegalArgumentException("from must be before or equal to to");
        }
    }
}
