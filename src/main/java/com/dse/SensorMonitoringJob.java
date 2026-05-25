package com.dse;

import org.apache.flink.api.common.eventtime.WatermarkStrategy;
import org.apache.flink.streaming.api.CheckpointingMode;
import org.apache.flink.streaming.api.datastream.DataStream;
import org.apache.flink.streaming.api.environment.StreamExecutionEnvironment;
import org.apache.flink.streaming.api.windowing.assigners.TumblingProcessingTimeWindows;
import org.apache.flink.streaming.api.windowing.time.Time;


public class SensorMonitoringJob {

    private static final double ALERT_THRESHOLD_C = 67.0;

    public static void main(String[] args) throws Exception {
        StreamExecutionEnvironment env = StreamExecutionEnvironment.getExecutionEnvironment();

        // Match the 2 task slots configured on the TaskManager
        env.setParallelism(2);

        // Checkpoint every 10s with exactly-once semantics
        env.enableCheckpointing(10_000L, CheckpointingMode.EXACTLY_ONCE);
        env.getCheckpointConfig().setMinPauseBetweenCheckpoints(5_000L);
        env.getCheckpointConfig().setCheckpointTimeout(60_000L);

        // 1. Source: synthetic IoT sensor readings (4 sensors, ~10 events/sec each)
        DataStream<SensorReading> readings = env
                .addSource(new SensorSource())
                .name("sensor-source")
                .returns(SensorReading.class);

        // 2. Key by sensor id and aggregate within 10s tumbling windows (processing time)
        DataStream<SensorAverage> averages = readings
                .assignTimestampsAndWatermarks(WatermarkStrategy.noWatermarks())
                .keyBy(r -> r.sensorId)
                .window(TumblingProcessingTimeWindows.of(Time.seconds(10)))
                .aggregate(new AverageAggregator())
                .name("10s-tumbling-avg");

        // 3. Threshold filter -> alerts
        DataStream<SensorAlert> alerts = averages
                .filter(a -> a.avgTemp > ALERT_THRESHOLD_C)
                .map(a -> new SensorAlert(a.sensorId, a.avgTemp, a.windowEnd, "HIGH_TEMP"))
                .returns(SensorAlert.class)
                .name("threshold-filter");

        // 4. Sinks (both go to stdout; check JobManager / TaskManager container logs)
        averages.print("AVG  ");
        alerts.print("ALERT");

        env.execute("DSE IoT Sensor Monitoring");
    }
}
