package lk.techmart.dto;

public class MetricDto {
    public String operation;
    public long calls;
    public long failures;
    public double averageMs;
    public double minMs;
    public double maxMs;

    public MetricDto() {
    }

    public MetricDto(String operation, long calls, long failures, double averageMs, double minMs, double maxMs) {
        this.operation = operation;
        this.calls = calls;
        this.failures = failures;
        this.averageMs = averageMs;
        this.minMs = minMs;
        this.maxMs = maxMs;
    }
}
