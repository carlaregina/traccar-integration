package com.fleet.adapters.traccar.dto;

/**
 * DTO para requisição de criação de device no Traccar.
 */
public class TraccarDeviceRequest {

    private String name;
    private String uniqueId;

    public TraccarDeviceRequest() {
    }

    public TraccarDeviceRequest(String name, String uniqueId) {
        this.name = name;
        this.uniqueId = uniqueId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getUniqueId() {
        return uniqueId;
    }

    public void setUniqueId(String uniqueId) {
        this.uniqueId = uniqueId;
    }
}
