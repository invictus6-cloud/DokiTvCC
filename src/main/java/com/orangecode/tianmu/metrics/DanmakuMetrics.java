package com.orangecode.tianmu.metrics;

import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.Gauge;
import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.Timer;
import org.springframework.stereotype.Component;

import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

@Component
public class DanmakuMetrics {

    private final Counter danmakuSentCounter;
    private final Counter danmakuReceivedCounter;
    private final Counter danmakuErrorCounter;
    private final AtomicInteger onlineUserGauge;
    private final Timer danmakuProcessTimer;

    public DanmakuMetrics(MeterRegistry meterRegistry) {
        this.danmakuSentCounter = Counter.builder("dokitv.danmaku.send.total")
                .description("Total danmaku messages sent by users")
                .register(meterRegistry);

        this.danmakuReceivedCounter = Counter.builder("dokitv.danmaku.receive.total")
                .description("Total danmaku messages received by server")
                .register(meterRegistry);

        this.danmakuErrorCounter = Counter.builder("dokitv.danmaku.errors.total")
                .description("Total danmaku processing errors")
                .register(meterRegistry);

        this.onlineUserGauge = new AtomicInteger(0);
        Gauge.builder("dokitv.danmaku.online.users", onlineUserGauge, AtomicInteger::get)
                .description("Current number of online WebSocket connections")
                .register(meterRegistry);

        this.danmakuProcessTimer = Timer.builder("dokitv.danmaku.process.time")
                .description("Danmaku processing latency")
                .publishPercentiles(0.5, 0.95, 0.99)
                .register(meterRegistry);
    }

    public void incrementSent() {
        danmakuSentCounter.increment();
    }

    public void incrementReceived() {
        danmakuReceivedCounter.increment();
    }

    public void incrementError() {
        danmakuErrorCounter.increment();
    }

    public void setOnlineUsers(int count) {
        onlineUserGauge.set(count);
    }

    public void recordProcessTime(long durationMillis) {
        danmakuProcessTimer.record(durationMillis, TimeUnit.MILLISECONDS);
    }
}
