package com.fleet.adapters.persistence;

import com.fleet.adapters.persistence.entity.PositionEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Repository JPA para PositionEntity.
 */
@Repository
public interface PositionJpaRepository extends JpaRepository<PositionEntity, UUID> {

    @Query("""
        SELECT p FROM PositionEntity p
        WHERE p.deviceId = :deviceId
        AND p.occurredAt >= :from
        AND p.occurredAt <= :to
        ORDER BY p.occurredAt ASC
        """)
    List<PositionEntity> findByDeviceIdAndPeriod(
        @Param("deviceId") Long deviceId,
        @Param("from") Instant from,
        @Param("to") Instant to
    );

    @Query("""
        SELECT p FROM PositionEntity p
        WHERE p.deviceId = :deviceId
        AND p.occurredAt = :occurredAt
        AND p.latitude = :latitude
        AND p.longitude = :longitude
        """)
    Optional<PositionEntity> findExisting(
        @Param("deviceId") Long deviceId,
        @Param("occurredAt") Instant occurredAt,
        @Param("latitude") Double latitude,
        @Param("longitude") Double longitude
    );
}
