package com.fleet.adapters.web.response;

/**
 * Response para device criado.
 */
public record DeviceResponse(
    long id,
    String name,
    String uniqueId
) {
}
