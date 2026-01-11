package com.fleet.application.dto;

import java.time.Instant;
import java.util.UUID;

/**
 * DTO de resultado representando uma posição.
 */
public record PositionResult(
    UUID id,
    long deviceId,
    double latitude,
    double longitude,
    Instant occurredAt
) {
}
