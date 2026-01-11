package com.fleet.application.usecase;

import com.fleet.application.dto.PositionResult;
import com.fleet.application.dto.SyncPositionsCommand;
import com.fleet.domain.device.DeviceId;
import com.fleet.domain.position.Position;
import com.fleet.domain.position.PositionRepository;
import com.fleet.domain.traccar.TraccarGateway;
import java.util.List;

/**
 * Use case para sincronizar posições do Traccar para o banco local.
 */
public class SyncPositionsUseCase {

    private final TraccarGateway traccarGateway;
    private final PositionRepository positionRepository;

    public SyncPositionsUseCase(TraccarGateway traccarGateway, PositionRepository positionRepository) {
        this.traccarGateway = traccarGateway;
        this.positionRepository = positionRepository;
    }

    public List<PositionResult> execute(SyncPositionsCommand command) {
        DeviceId deviceId = DeviceId.of(command.deviceId());

        List<Position> traccarPositions = traccarGateway.fetchPositions(
            deviceId,
            command.from(),
            command.to()
        );

        if (traccarPositions.isEmpty()) {
            return List.of();
        }

        List<Position> savedPositions = positionRepository.saveAll(traccarPositions);

        return savedPositions.stream()
            .map(this::toResult)
            .toList();
    }

    private PositionResult toResult(Position position) {
        return new PositionResult(
            position.id(),
            position.deviceId().value(),
            position.coordinate().latitude(),
            position.coordinate().longitude(),
            position.occurredAt()
        );
    }
}
