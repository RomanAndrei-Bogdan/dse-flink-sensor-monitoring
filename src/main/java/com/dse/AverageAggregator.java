package com.dse;

import org.apache.flink.api.common.functions.AggregateFunction;


public class AverageAggregator
        implements AggregateFunction<SensorReading, AverageAggregator.Acc, SensorAverage> {

    public static class Acc {
        public String sensorId = "";
        public double sum = 0.0;
        public long count = 0L;
        public long lastTs = 0L;
    }

    @Override
    public Acc createAccumulator() {
        return new Acc();
    }

    @Override
    public Acc add(SensorReading r, Acc acc) {
        acc.sensorId = r.sensorId;
        acc.sum += r.temperature;
        acc.count += 1;
        acc.lastTs = Math.max(acc.lastTs, r.timestamp);
        return acc;
    }

    @Override
    public SensorAverage getResult(Acc acc) {
        double avg = acc.count == 0 ? 0.0 : acc.sum / acc.count;
        return new SensorAverage(acc.sensorId, avg, acc.count, acc.lastTs);
    }

    @Override
    public Acc merge(Acc a, Acc b) {
        Acc out = new Acc();
        out.sensorId = a.sensorId.isEmpty() ? b.sensorId : a.sensorId;
        out.sum = a.sum + b.sum;
        out.count = a.count + b.count;
        out.lastTs = Math.max(a.lastTs, b.lastTs);
        return out;
    }
}
