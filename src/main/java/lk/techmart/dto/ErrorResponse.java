package lk.techmart.dto;

import java.time.LocalDateTime;

public class ErrorResponse {
    public String error;
    public int status;
    public LocalDateTime timestamp;

    public ErrorResponse() {
    }

    public ErrorResponse(String error, int status) {
        this.error = error;
        this.status = status;
        this.timestamp = LocalDateTime.now();
    }
}
