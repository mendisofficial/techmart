package lk.techmart.resource;

import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;
import lk.techmart.dto.ErrorResponse;
import lk.techmart.ejb.BusinessException;

@Provider
public class ApiExceptionMapper implements ExceptionMapper<Throwable> {
    @Override
    public Response toResponse(Throwable exception) {
        if (exception instanceof BusinessException businessException) {
            return Response.status(businessException.getHttpStatus())
                    .entity(new ErrorResponse(businessException.getMessage(), businessException.getHttpStatus()))
                    .build();
        }

        return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                .entity(new ErrorResponse(safeMessage(exception), 500))
                .build();
    }

    private String safeMessage(Throwable exception) {
        String message = exception.getMessage();
        return message == null || message.isBlank() ? "Unexpected server error." : message;
    }
}
