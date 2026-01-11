package com.fleet.adapters.web.response;

import java.time.Instant;
import java.util.UUID;

/**
 * Response para posição.
 */
public record PositionResponse(
    UUID id,
    long deviceId,
    double latitude,
    double longitude,
    Instant occurredAt
) {
}
