package com.fleet.application.usecase;

import com.fleet.application.dto.CreateDeviceCommand;
import com.fleet.domain.device.Device;
import com.fleet.domain.device.DeviceName;
import com.fleet.domain.traccar.TraccarGateway;

/**
 * Use case para criar um device no Traccar.
 */
public class CreateDeviceUseCase {

    private final TraccarGateway traccarGateway;

    public CreateDeviceUseCase(TraccarGateway traccarGateway) {
        this.traccarGateway = traccarGateway;
    }

    public Device execute(CreateDeviceCommand command) {
        DeviceName name = DeviceName.of(command.name());
        return traccarGateway.createDevice(name);
    }
}
