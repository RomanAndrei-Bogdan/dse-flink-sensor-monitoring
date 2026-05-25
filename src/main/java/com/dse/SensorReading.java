package com.dse;

import java.io.Serializable;

/** Single reading emitted by a simulated IoT temperature sensor. */
public class SensorReading implements Serializable {
    private static final long serialVersionUID = 1L;

    public String sensorId;
    public double temperature;
    public long timestamp;

    public SensorReading() {}

    public SensorReading(String sensorId, double temperature, long timestamp) {
        this.sensorId = sensorId;
        this.temperature = temperature;
        this.timestamp = timestamp;
    }

    @Override
    public String toString() {
        return String.format("SensorReading{id=%s, temp=%.2f, ts=%d}", sensorId, temperature, timestamp);
    }
}
