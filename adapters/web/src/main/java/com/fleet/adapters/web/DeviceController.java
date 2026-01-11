package com.fleet.adapters.web;

import com.fleet.adapters.web.response.DeviceResponse;
import com.fleet.adapters.web.response.PositionResponse;
import com.fleet.application.dto.CreateDeviceCommand;
import com.fleet.application.dto.PositionResult;
import com.fleet.application.dto.SyncPositionsCommand;
import com.fleet.application.usecase.CreateDeviceUseCase;
import com.fleet.application.usecase.SyncPositionsUseCase;
import com.fleet.domain.device.Device;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.time.Instant;
import java.util.List;

/**
 * Controller REST para operações de Device.
 */
@RestController
@RequestMapping("/api/devices")
public class DeviceController {

    private static final Logger log = LoggerFactory.getLogger(DeviceController.class);

    private final CreateDeviceUseCase createDeviceUseCase;
    private final SyncPositionsUseCase syncPositionsUseCase;

    public DeviceController(CreateDeviceUseCase createDeviceUseCase,
                           SyncPositionsUseCase syncPositionsUseCase) {
        this.createDeviceUseCase = createDeviceUseCase;
        this.syncPositionsUseCase = syncPositionsUseCase;
    }

    /**
     * POST /api/devices?name=Carro-01
     * Cria device no Traccar e retorna o payload.
     */
    @PostMapping
    public ResponseEntity<DeviceResponse> createDevice(@RequestParam String name) {
        log.info("Creating device with name: {}", name);

        CreateDeviceCommand command = new CreateDeviceCommand(name);
        Device device = createDeviceUseCase.execute(command);

        DeviceResponse response = new DeviceResponse(
            device.id().value(),
            device.name().value(),
            device.uniqueId()
        );

        log.info("Device created successfully with id: {}", device.id());
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    /**
     * POST /api/devices/{deviceId}/sync?from=ISO&to=ISO
     * Busca posições no Traccar e persiste no Postgres da API.
     */
    @PostMapping("/{deviceId}/sync")
    public ResponseEntity<List<PositionResponse>> syncPositions(
            @PathVariable long deviceId,
            @RequestParam Instant from,
            @RequestParam Instant to) {

        log.info("Syncing positions for device {} from {} to {}", deviceId, from, to);

        SyncPositionsCommand command = new SyncPositionsCommand(deviceId, from, to);
        List<PositionResult> results = syncPositionsUseCase.execute(command);

        List<PositionResponse> response = results.stream()
            .map(this::toResponse)
            .toList();

        log.info("Synced {} positions for device {}", response.size(), deviceId);
        return ResponseEntity.ok(response);
    }

    private PositionResponse toResponse(PositionResult result) {
        return new PositionResponse(
            result.id(),
            result.deviceId(),
            result.latitude(),
            result.longitude(),
            result.occurredAt()
        );
    }
}
