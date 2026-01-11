package com.fleet.application.dto;

/**
 * Command para criar um device.
 */
public record CreateDeviceCommand(String name) {

    public CreateDeviceCommand {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("name is required");
        }
    }
}
