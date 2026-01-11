package com.fleet.adapters.traccar;

import com.fleet.adapters.traccar.dto.TraccarDeviceRequest;
import com.fleet.adapters.traccar.dto.TraccarDeviceResponse;
import com.fleet.adapters.traccar.dto.TraccarPositionResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.*;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;
import java.time.Instant;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * Client HTTP para comunicação com API do Traccar.
 */
@Component
public class TraccarClient {

    private static final Logger log = LoggerFactory.getLogger(TraccarClient.class);
    private static final DateTimeFormatter ISO_FORMATTER = DateTimeFormatter.ISO_INSTANT;

    private final RestTemplate restTemplate;
    private final TraccarConfig config;

    public TraccarClient(RestTemplate traccarRestTemplate, TraccarConfig config) {
        this.restTemplate = traccarRestTemplate;
        this.config = config;
    }

    /**
     * Cria um device no Traccar.
     */
    public TraccarDeviceResponse createDevice(TraccarDeviceRequest request) {
        String url = config.getBaseUrl() + "/devices";
        log.info("Creating device in Traccar: {}", request.getName());

        HttpEntity<TraccarDeviceRequest> entity = new HttpEntity<>(request, createHeaders());

        ResponseEntity<TraccarDeviceResponse> response = restTemplate.exchange(
            url,
            HttpMethod.POST,
            entity,
            TraccarDeviceResponse.class
        );

        log.info("Device created in Traccar with id: {}", response.getBody().getId());
        return response.getBody();
    }

    /**
     * Busca posições de um device no Traccar.
     */
    public List<TraccarPositionResponse> fetchPositions(long deviceId, Instant from, Instant to) {
        String url = UriComponentsBuilder
            .fromUriString(config.getBaseUrl() + "/positions")
            .queryParam("deviceId", deviceId)
            .queryParam("from", formatInstant(from))
            .queryParam("to", formatInstant(to))
            .build()
            .toUriString();

        log.info("Fetching positions from Traccar for device {}: {} to {}", deviceId, from, to);

        HttpEntity<Void> entity = new HttpEntity<>(createHeaders());

        ResponseEntity<List<TraccarPositionResponse>> response = restTemplate.exchange(
            url,
            HttpMethod.GET,
            entity,
            new ParameterizedTypeReference<>() {}
        );

        List<TraccarPositionResponse> positions = response.getBody();
        log.info("Fetched {} positions from Traccar for device {}",
            positions != null ? positions.size() : 0, deviceId);

        return positions != null ? positions : List.of();
    }

    private HttpHeaders createHeaders() {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.set(HttpHeaders.AUTHORIZATION, config.getAuthHeader());
        return headers;
    }

    private String formatInstant(Instant instant) {
        return ISO_FORMATTER.format(instant);
    }
}
