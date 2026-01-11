package com.fleet.domain.device;

import com.fleet.domain.exception.ValidationException;
import java.util.Objects;

/**
 * Value Object representando o nome de um device.
 */
public final class DeviceName {

    private static final int MAX_LENGTH = 128;
    private final String value;

    private DeviceName(String value) {
        this.value = value;
    }

    public static DeviceName of(String value) {
        if (value == null || value.isBlank()) {
            throw new ValidationException("DeviceName cannot be blank");
        }
        String trimmed = value.trim();
        if (trimmed.length() > MAX_LENGTH) {
            throw new ValidationException("DeviceName cannot exceed " + MAX_LENGTH + " characters");
        }
        return new DeviceName(trimmed);
    }

    public String value() {
        return value;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        DeviceName that = (DeviceName) o;
        return Objects.equals(value, that.value);
    }

    @Override
    public int hashCode() {
        return Objects.hash(value);
    }

    @Override
    public String toString() {
        return value;
    }
}
