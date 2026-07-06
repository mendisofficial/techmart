package lk.techmart.ejb;

import jakarta.ejb.ApplicationException;

@ApplicationException(rollback = true)
public class BusinessException extends RuntimeException {
    private final int httpStatus;

    public BusinessException(String message, int httpStatus) {
        super(message);
        this.httpStatus = httpStatus;
    }

    public int getHttpStatus() {
        return httpStatus;
    }

    public static BusinessException badRequest(String message) {
        return new BusinessException(message, 400);
    }

    public static BusinessException notFound(String message) {
        return new BusinessException(message, 404);
    }

    public static BusinessException conflict(String message) {
        return new BusinessException(message, 409);
    }
}
