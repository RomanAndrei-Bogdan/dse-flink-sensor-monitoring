package com.dse;

import java.io.Serializable;

/** Windowed average for one sensor over one 10s tumbling window. */
public class SensorAverage implements Serializable {
    private static final long serialVersionUID = 1L;

    public String sensorId;
    public double avgTemp;
    public long count;
    public long windowEnd;

    public SensorAverage() {}

    public SensorAverage(String sensorId, double avgTemp, long count, long windowEnd) {
        this.sensorId = sensorId;
        this.avgTemp = avgTemp;
        this.count = count;
        this.windowEnd = windowEnd;
    }

    @Override
    public String toString() {
        return String.format("SensorAverage{id=%s, avg=%.2f, n=%d, windowEnd=%d}",
                sensorId, avgTemp, count, windowEnd);
    }
}
