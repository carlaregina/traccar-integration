package com.fleet.adapters.traccar;

import com.fleet.adapters.traccar.dto.TraccarDeviceRequest;
import com.fleet.adapters.traccar.dto.TraccarDeviceResponse;
import com.fleet.adapters.traccar.dto.TraccarPositionResponse;
import com.fleet.domain.device.Device;
import com.fleet.domain.device.DeviceId;
import com.fleet.domain.device.DeviceName;
import com.fleet.domain.position.Coordinate;
import com.fleet.domain.position.Position;
import com.fleet.domain.traccar.TraccarGateway;
import org.springframework.stereotype.Component;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

/**
 * Adapter que implementa TraccarGateway usando TraccarClient.
 */
@Component
public class TraccarGatewayAdapter implements TraccarGateway {

    private final TraccarClient traccarClient;

    public TraccarGatewayAdapter(TraccarClient traccarClient) {
        this.traccarClient = traccarClient;
    }

    @Override
    public Device createDevice(DeviceName name) {
        // Gera uniqueId baseado no nome + timestamp para POC
        String uniqueId = generateUniqueId(name.value());

        TraccarDeviceRequest request = new TraccarDeviceRequest(name.value(), uniqueId);
        TraccarDeviceResponse response = traccarClient.createDevice(request);

        return Device.create(
            DeviceId.of(response.getId()),
            DeviceName.of(response.getName()),
            response.getUniqueId()
        );
    }

    @Override
    public List<Position> fetchPositions(DeviceId deviceId, Instant from, Instant to) {
        List<TraccarPositionResponse> traccarPositions = traccarClient.fetchPositions(
            deviceId.value(),
            from,
            to
        );

        return traccarPositions.stream()
            .map(pos -> toDomainPosition(deviceId, pos))
            .toList();
    }

    private Position toDomainPosition(DeviceId deviceId, TraccarPositionResponse traccarPosition) {
        Coordinate coordinate = Coordinate.of(
            traccarPosition.getLatitude(),
            traccarPosition.getLongitude()
        );

        // Usa deviceTime como timestamp da posição (quando o GPS registrou)
        Instant occurredAt = traccarPosition.getDeviceTime() != null
            ? traccarPosition.getDeviceTime()
            : traccarPosition.getFixTime();

        return Position.create(deviceId, coordinate, occurredAt);
    }

    private String generateUniqueId(String name) {
        // Para POC: nome normalizado + timestamp curto
        String normalized = name.toLowerCase()
            .replaceAll("[^a-z0-9]", "")
            .substring(0, Math.min(name.length(), 10));
        return normalized + "-" + System.currentTimeMillis();
    }
}
