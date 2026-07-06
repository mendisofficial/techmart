package lk.techmart.ejb;

import lk.techmart.dto.MetricDto;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PerformanceMonitorBeanTest {
    @Test
    void tracksSuccessfulOperationMetrics() {
        PerformanceMonitorBean monitor = new PerformanceMonitorBean();

        String result = monitor.track("sample.operation", () -> "OK");
        List<MetricDto> metrics = monitor.snapshot();

        assertEquals("OK", result);
        MetricDto metric = metrics.stream()
                .filter(row -> row.operation.equals("sample.operation"))
                .findFirst()
                .orElseThrow();
        assertEquals(1, metric.calls);
        assertEquals(0, metric.failures);
        assertTrue(metric.averageMs >= 0);
    }

    @Test
    void tracksFailedOperationMetrics() {
        PerformanceMonitorBean monitor = new PerformanceMonitorBean();

        try {
            monitor.track("sample.failure", () -> {
                throw new IllegalStateException("boom");
            });
        } catch (IllegalStateException ignored) {
        }

        MetricDto metric = monitor.snapshot().stream()
                .filter(row -> row.operation.equals("sample.failure"))
                .findFirst()
                .orElseThrow();
        assertEquals(1, metric.calls);
        assertEquals(1, metric.failures);
    }
}
