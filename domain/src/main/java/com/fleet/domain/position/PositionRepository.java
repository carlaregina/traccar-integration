package com.fleet.domain.position;

import com.fleet.domain.device.DeviceId;
import java.time.Instant;
import java.util.List;

/**
 * Port (interface) para persistência de Position.
 * Implementação fica no adapter de persistence.
 */
public interface PositionRepository {

    /**
     * Salva uma posição de forma idempotente.
     * Se já existir posição com mesma combinação (deviceId, occurredAt, lat, lon),
     * não duplica.
     */
    Position save(Position position);

    /**
     * Salva múltiplas posições de forma idempotente.
     */
    List<Position> saveAll(List<Position> positions);

    /**
     * Busca posições de um device em um intervalo de tempo.
     */
    List<Position> findByDeviceIdAndPeriod(DeviceId deviceId, Instant from, Instant to);
}
