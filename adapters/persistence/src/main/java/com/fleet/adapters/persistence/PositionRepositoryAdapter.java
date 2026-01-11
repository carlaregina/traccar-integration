package com.fleet.adapters.persistence;

import com.fleet.adapters.persistence.entity.PositionEntity;
import com.fleet.domain.device.DeviceId;
import com.fleet.domain.position.Coordinate;
import com.fleet.domain.position.Position;
import com.fleet.domain.position.PositionRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Adapter que implementa PositionRepository usando JPA.
 */
@Component
public class PositionRepositoryAdapter implements PositionRepository {

    private static final Logger log = LoggerFactory.getLogger(PositionRepositoryAdapter.class);

    private final PositionJpaRepository jpaRepository;

    public PositionRepositoryAdapter(PositionJpaRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    @Transactional
    public Position save(Position position) {
        // Verifica se já existe (idempotência)
        Optional<PositionEntity> existing = jpaRepository.findExisting(
            position.deviceId().value(),
            position.occurredAt(),
            position.coordinate().latitude(),
            position.coordinate().longitude()
        );

        if (existing.isPresent()) {
            log.debug("Position already exists, returning existing: deviceId={}, occurredAt={}",
                position.deviceId(), position.occurredAt());
            return toDomain(existing.get());
        }

        PositionEntity entity = toEntity(position);
        PositionEntity saved = jpaRepository.save(entity);
        log.debug("Position saved: {}", saved.getId());
        return toDomain(saved);
    }

    @Override
    @Transactional
    public List<Position> saveAll(List<Position> positions) {
        List<Position> result = new ArrayList<>();

        for (Position position : positions) {
            Position saved = save(position);
            result.add(saved);
        }

        log.info("Saved {} positions (with idempotency check)", result.size());
        return result;
    }

    @Override
    @Transactional(readOnly = true)
    public List<Position> findByDeviceIdAndPeriod(DeviceId deviceId, Instant from, Instant to) {
        List<PositionEntity> entities = jpaRepository.findByDeviceIdAndPeriod(
            deviceId.value(),
            from,
            to
        );

        log.debug("Found {} positions for device {} between {} and {}",
            entities.size(), deviceId, from, to);

        return entities.stream()
            .map(this::toDomain)
            .toList();
    }

    private PositionEntity toEntity(Position position) {
        return new PositionEntity(
            position.id(),
            position.deviceId().value(),
            position.coordinate().latitude(),
            position.coordinate().longitude(),
            position.occurredAt()
        );
    }

    private Position toDomain(PositionEntity entity) {
        return Position.reconstitute(
            entity.getId(),
            DeviceId.of(entity.getDeviceId()),
            Coordinate.of(entity.getLatitude(), entity.getLongitude()),
            entity.getOccurredAt()
        );
    }
}
