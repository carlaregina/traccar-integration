package com.fleet.adapters.web;

import com.fleet.adapters.web.response.PositionResponse;
import com.fleet.application.dto.GetPositionsQuery;
import com.fleet.application.dto.PositionResult;
import com.fleet.application.usecase.GetPositionsUseCase;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.time.Instant;
import java.util.List;

/**
 * Controller REST para consulta de posições.
 */
@RestController
@RequestMapping("/api/devices")
public class PositionController {

    private static final Logger log = LoggerFactory.getLogger(PositionController.class);

    private final GetPositionsUseCase getPositionsUseCase;

    public PositionController(GetPositionsUseCase getPositionsUseCase) {
        this.getPositionsUseCase = getPositionsUseCase;
    }

    /**
     * GET /api/devices/{deviceId}/positions?from=ISO&to=ISO
     * Retorna posições do banco de dados local.
     */
    @GetMapping("/{deviceId}/positions")
    public ResponseEntity<List<PositionResponse>> getPositions(
            @PathVariable long deviceId,
            @RequestParam Instant from,
            @RequestParam Instant to) {

        log.info("Getting positions for device {} from {} to {}", deviceId, from, to);

        GetPositionsQuery query = new GetPositionsQuery(deviceId, from, to);
        List<PositionResult> results = getPositionsUseCase.execute(query);

        List<PositionResponse> response = results.stream()
            .map(this::toResponse)
            .toList();

        log.info("Found {} positions for device {}", response.size(), deviceId);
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
