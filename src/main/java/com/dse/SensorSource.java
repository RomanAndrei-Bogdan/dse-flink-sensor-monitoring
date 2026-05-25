package com.dse;

import org.apache.flink.streaming.api.functions.source.SourceFunction;

import java.util.Random;

/**
 * Generates synthetic readings for 4 sensors. Most readings cluster around 60-70 C;
 * each sensor occasionally spikes above 75 C so the alert filter has something to fire on.
 *
 * Note: SourceFunction is deprecated as of Flink 1.17 in favor of the new Source API,
 * but it remains fully functional and is sufficient for this demo workload.
 */
public class SensorSource implements SourceFunction<SensorReading> {
    private static final long serialVersionUID = 1L;

    private volatile boolean running = true;
    private static final String[] SENSORS = {"sensor-1", "sensor-2", "sensor-3", "sensor-4"};

    @Override
    public void run(SourceContext<SensorReading> ctx) throws Exception {
        Random rnd = new Random(42);
        while (running) {
            for (String id : SENSORS) {
                double base = 65.0;
                double noise = rnd.nextGaussian() * 4.0;
                // ~10% of readings spike high to trigger alerts
                double spike = rnd.nextDouble() < 0.30 ? 30.0 + rnd.nextDouble() * 10.0 : 0.0;
                double temp = base + noise + spike;
                ctx.collect(new SensorReading(id, temp, System.currentTimeMillis()));
            }
            Thread.sleep(100); // ~10 events/sec per sensor = 40 events/sec total
        }
    }

    @Override
    public void cancel() {
        running = false;
    }
}
