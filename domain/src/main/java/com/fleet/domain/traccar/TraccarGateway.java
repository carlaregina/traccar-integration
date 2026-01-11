package com.fleet.domain.traccar;

import com.fleet.domain.device.Device;
import com.fleet.domain.device.DeviceId;
import com.fleet.domain.device.DeviceName;
import com.fleet.domain.position.Position;
import java.time.Instant;
import java.util.List;

/**
 * Port (interface) para integração com Traccar.
 * Implementação fica no adapter de traccar.
 */
public interface TraccarGateway {

    /**
     * Cria um novo device no Traccar.
     */
    Device createDevice(DeviceName name);

    /**
     * Busca posições de um device no Traccar em um intervalo de tempo.
     */
    List<Position> fetchPositions(DeviceId deviceId, Instant from, Instant to);
}
