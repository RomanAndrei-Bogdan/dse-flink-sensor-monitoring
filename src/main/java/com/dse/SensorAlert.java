package com.dse;

import java.io.Serializable;

public class SensorAlert implements Serializable {
    private static final long serialVersionUID = 1L;

    public String sensorId;
    public double avgTemp;
    public long windowEnd;
    public String alertType;

    public SensorAlert() {}

    public SensorAlert(String sensorId, double avgTemp, long windowEnd, String alertType) {
        this.sensorId = sensorId;
        this.avgTemp = avgTemp;
        this.windowEnd = windowEnd;
        this.alertType = alertType;
    }

    @Override
    public String toString() {
        return String.format("SensorAlert{type=%s, id=%s, avg=%.2f, windowEnd=%d}",
                alertType, sensorId, avgTemp, windowEnd);
    }
}
