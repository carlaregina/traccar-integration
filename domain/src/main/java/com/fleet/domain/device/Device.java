package com.fleet.domain.device;

import java.util.Objects;

/**
 * Entidade de domínio representando um Device.
 */
public final class Device {

    private final DeviceId id;
    private final DeviceName name;
    private final String uniqueId;

    private Device(DeviceId id, DeviceName name, String uniqueId) {
        this.id = id;
        this.name = name;
        this.uniqueId = uniqueId;
    }

    public static Device create(DeviceId id, DeviceName name, String uniqueId) {
        Objects.requireNonNull(id, "Device id is required");
        Objects.requireNonNull(name, "Device name is required");
        Objects.requireNonNull(uniqueId, "Device uniqueId is required");
        return new Device(id, name, uniqueId);
    }

    public DeviceId id() {
        return id;
    }

    public DeviceName name() {
        return name;
    }

    public String uniqueId() {
        return uniqueId;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Device device = (Device) o;
        return Objects.equals(id, device.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return "Device{id=" + id + ", name=" + name + ", uniqueId='" + uniqueId + "'}";
    }
}
