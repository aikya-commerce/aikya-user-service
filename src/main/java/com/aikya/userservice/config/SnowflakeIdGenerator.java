package com.aikya.userservice.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/**
 * Generates Twitter Snowflake-style 64-bit IDs.
 *
 * Worker IDs must be unique across all concurrently running AIKYA instances.
 * The default worker ID is intended only for a single local instance.
 */
@Component
public class SnowflakeIdGenerator {

    private static final long CUSTOM_EPOCH = 1_704_067_200_000L; // 2024-01-01T00:00:00Z
    private static final long MAX_WORKER_ID = (1L << 10) - 1;
    private static final long MAX_SEQUENCE = (1L << 12) - 1;
    private static final int TIMESTAMP_SHIFT = 22;
    private static final int WORKER_ID_SHIFT = 12;
    private static final long MAX_TIMESTAMP_OFFSET = (1L << 41) - 1;

    private final long workerId;
    private long lastTimestamp = -1L;
    private long sequence = 0L;

    public SnowflakeIdGenerator(
            @Value("${aikya.id.snowflake.worker-id:1}") long workerId) {
        if (workerId < 0 || workerId > MAX_WORKER_ID) {
            throw new IllegalArgumentException(
                    "Snowflake worker ID must be between 0 and " + MAX_WORKER_ID);
        }
        this.workerId = workerId;
    }

    public synchronized long nextId() {
        long timestamp = System.currentTimeMillis();

        if (timestamp < lastTimestamp) {
            throw new IllegalStateException(
                    "System clock moved backwards; refusing to generate a duplicate Snowflake ID");
        }

        if (timestamp == lastTimestamp) {
            sequence = (sequence + 1) & MAX_SEQUENCE;
            if (sequence == 0) {
                timestamp = waitUntilNextMillis(lastTimestamp);
            }
        } else {
            sequence = 0;
        }

        if (timestamp < CUSTOM_EPOCH) {
            throw new IllegalStateException("Current time is earlier than the Snowflake custom epoch");
        }

        long timestampOffset = timestamp - CUSTOM_EPOCH;
        if (timestampOffset > MAX_TIMESTAMP_OFFSET) {
            throw new IllegalStateException("Snowflake timestamp range has been exhausted");
        }

        lastTimestamp = timestamp;
        return (timestampOffset << TIMESTAMP_SHIFT)
                | (workerId << WORKER_ID_SHIFT)
                | sequence;
    }

    private long waitUntilNextMillis(long previousTimestamp) {
        long timestamp = System.currentTimeMillis();
        while (timestamp <= previousTimestamp) {
            try {
                Thread.sleep(1);
            } catch (InterruptedException exception) {
                Thread.currentThread().interrupt();
                throw new IllegalStateException(
                        "Interrupted while waiting for the next millisecond to generate a Snowflake ID",
                        exception);
            }
            timestamp = System.currentTimeMillis();
        }
        return timestamp;
    }
}
