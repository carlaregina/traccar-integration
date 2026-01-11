package com.fleet.domain.device;

import com.fleet.domain.exception.ValidationException;
import java.util.Objects;

/**
 * Value Object representando o ID de um device.
 * Na POC, usamos o ID numérico do Traccar diretamente.
 * Em produção, deve existir mapeamento domainDeviceId -> traccarDeviceId.
 */
public final class DeviceId {

    private final long value;

    private DeviceId(long value) {
        this.value = value;
    }

    public static DeviceId of(long value) {
        if (value <= 0) {
            throw new ValidationException("DeviceId must be positive");
        }
        return new DeviceId(value);
    }

    public long value() {
        return value;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        DeviceId deviceId = (DeviceId) o;
        return value == deviceId.value;
    }

    @Override
    public int hashCode() {
        return Objects.hash(value);
    }

    @Override
    public String toString() {
        return String.valueOf(value);
    }
}
