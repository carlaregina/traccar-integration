package com.fleet.application.usecase;

import com.fleet.application.dto.GetPositionsQuery;
import com.fleet.application.dto.PositionResult;
import com.fleet.domain.device.DeviceId;
import com.fleet.domain.position.Position;
import com.fleet.domain.position.PositionRepository;
import java.util.List;

/**
 * Use case para buscar posições do banco de dados local.
 */
public class GetPositionsUseCase {

    private final PositionRepository positionRepository;

    public GetPositionsUseCase(PositionRepository positionRepository) {
        this.positionRepository = positionRepository;
    }

    public List<PositionResult> execute(GetPositionsQuery query) {
        DeviceId deviceId = DeviceId.of(query.deviceId());

        List<Position> positions = positionRepository.findByDeviceIdAndPeriod(
            deviceId,
            query.from(),
            query.to()
        );

        return positions.stream()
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
