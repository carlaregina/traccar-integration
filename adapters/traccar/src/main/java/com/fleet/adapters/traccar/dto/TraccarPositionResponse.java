package com.fleet.adapters.traccar.dto;

import java.time.Instant;

/**
 * DTO para resposta de posição do Traccar.
 */
public class TraccarPositionResponse {

    private Long id;
    private Long deviceId;
    private Double latitude;
    private Double longitude;
    private Double altitude;
    private Double speed;
    private Double course;
    private Instant deviceTime;
    private Instant fixTime;
    private Instant serverTime;
    private Boolean valid;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getDeviceId() {
        return deviceId;
    }

    public void setDeviceId(Long deviceId) {
        this.deviceId = deviceId;
    }

    public Double getLatitude() {
        return latitude;
    }

    public void setLatitude(Double latitude) {
        this.latitude = latitude;
    }

    public Double getLongitude() {
        return longitude;
    }

    public void setLongitude(Double longitude) {
        this.longitude = longitude;
    }

    public Double getAltitude() {
        return altitude;
    }

    public void setAltitude(Double altitude) {
        this.altitude = altitude;
    }

    public Double getSpeed() {
        return speed;
    }

    public void setSpeed(Double speed) {
        this.speed = speed;
    }

    public Double getCourse() {
        return course;
    }

    public void setCourse(Double course) {
        this.course = course;
    }

    public Instant getDeviceTime() {
        return deviceTime;
    }

    public void setDeviceTime(Instant deviceTime) {
        this.deviceTime = deviceTime;
    }

    public Instant getFixTime() {
        return fixTime;
    }

    public void setFixTime(Instant fixTime) {
        this.fixTime = fixTime;
    }

    public Instant getServerTime() {
        return serverTime;
    }

    public void setServerTime(Instant serverTime) {
        this.serverTime = serverTime;
    }

    public Boolean getValid() {
        return valid;
    }

    public void setValid(Boolean valid) {
        this.valid = valid;
    }
}
