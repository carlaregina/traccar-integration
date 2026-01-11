package com.fleet.domain.position;

import com.fleet.domain.device.DeviceId;
import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

/**
 * Entidade de domínio representando uma posição GPS.
 */
public final class Position {

    private final UUID id;
    private final DeviceId deviceId;
    private final Coordinate coordinate;
    private final Instant occurredAt;

    private Position(UUID id, DeviceId deviceId, Coordinate coordinate, Instant occurredAt) {
        this.id = id;
        this.deviceId = deviceId;
        this.coordinate = coordinate;
        this.occurredAt = occurredAt;
    }

    public static Position create(DeviceId deviceId, Coordinate coordinate, Instant occurredAt) {
        Objects.requireNonNull(deviceId, "deviceId is required");
        Objects.requireNonNull(coordinate, "coordinate is required");
        Objects.requireNonNull(occurredAt, "occurredAt is required");
        return new Position(UUID.randomUUID(), deviceId, coordinate, occurredAt);
    }

    public static Position reconstitute(UUID id, DeviceId deviceId, Coordinate coordinate, Instant occurredAt) {
        Objects.requireNonNull(id, "id is required");
        Objects.requireNonNull(deviceId, "deviceId is required");
        Objects.requireNonNull(coordinate, "coordinate is required");
        Objects.requireNonNull(occurredAt, "occurredAt is required");
        return new Position(id, deviceId, coordinate, occurredAt);
    }

    public UUID id() {
        return id;
    }

    public DeviceId deviceId() {
        return deviceId;
    }

    public Coordinate coordinate() {
        return coordinate;
    }

    public Instant occurredAt() {
        return occurredAt;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Position position = (Position) o;
        return Objects.equals(id, position.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return "Position{deviceId=" + deviceId + ", coordinate=" + coordinate + ", occurredAt=" + occurredAt + "}";
    }
}
