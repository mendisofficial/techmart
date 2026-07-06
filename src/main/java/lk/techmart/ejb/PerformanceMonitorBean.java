package lk.techmart.ejb;

import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import jakarta.ejb.ConcurrencyManagement;
import jakarta.ejb.ConcurrencyManagementType;
import jakarta.ejb.Lock;
import jakarta.ejb.LockType;
import jakarta.ejb.Singleton;
import jakarta.ejb.Startup;
import lk.techmart.dto.MetricDto;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Supplier;

@Singleton
@Startup
@ConcurrencyManagement(ConcurrencyManagementType.CONTAINER)
public class PerformanceMonitorBean {
    private final Map<String, OperationMetric> metrics = new ConcurrentHashMap<>();

    @PostConstruct
    public void start() {
        record("application.startup", 0, true);
    }

    @PreDestroy
    public void stop() {
        record("application.shutdown", 0, true);
    }

    public <T> T track(String operation, Supplier<T> action) {
        long start = System.nanoTime();
        boolean success = false;
        try {
            T result = action.get();
            success = true;
            return result;
        } finally {
            record(operation, System.nanoTime() - start, success);
        }
    }

    public void track(String operation, Runnable action) {
        long start = System.nanoTime();
        boolean success = false;
        try {
            action.run();
            success = true;
        } finally {
            record(operation, System.nanoTime() - start, success);
        }
    }

    @Lock(LockType.WRITE)
    public void record(String operation, long elapsedNanos, boolean success) {
        metrics.computeIfAbsent(operation, OperationMetric::new).record(elapsedNanos, success);
    }

    @Lock(LockType.READ)
    public List<MetricDto> snapshot() {
        List<MetricDto> snapshot = new ArrayList<>();
        for (OperationMetric metric : metrics.values()) {
            snapshot.add(metric.toDto());
        }
        snapshot.sort(Comparator.comparing(metric -> metric.operation));
        return snapshot;
    }

    @Lock(LockType.WRITE)
    public void reset() {
        metrics.clear();
        record("metrics.reset", 0, true);
    }

    private static final class OperationMetric {
        private final String operation;
        private long calls;
        private long failures;
        private long totalNanos;
        private long minNanos = Long.MAX_VALUE;
        private long maxNanos;

        private OperationMetric(String operation) {
            this.operation = operation;
        }

        private void record(long elapsedNanos, boolean success) {
            calls++;
            if (!success) {
                failures++;
            }
            totalNanos += elapsedNanos;
            minNanos = Math.min(minNanos, elapsedNanos);
            maxNanos = Math.max(maxNanos, elapsedNanos);
        }

        private MetricDto toDto() {
            double averageMs = calls == 0 ? 0 : toMs(totalNanos) / calls;
            double minMs = minNanos == Long.MAX_VALUE ? 0 : toMs(minNanos);
            return new MetricDto(operation, calls, failures, averageMs, minMs, toMs(maxNanos));
        }

        private double toMs(long nanos) {
            return nanos / 1_000_000.0;
        }
    }
}
