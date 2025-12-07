package dhkthn.identityservice.exception;

import dhkthn.identityservice.dto.response.ApiError;
import jakarta.servlet.http.HttpServletRequest;
import lombok.NonNull;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

import java.time.LocalDateTime;

@ControllerAdvice
public class GlobalExceptionHandler {
    private ResponseEntity<@NonNull ApiError> buildErrorResponse(HttpStatus status, String message, HttpServletRequest req) {
        ApiError apiError = new ApiError(
                LocalDateTime.now(),
                status.value(),
                status.getReasonPhrase(),
                message,
                req.getRequestURI()
        );
        return ResponseEntity.status(status).body(apiError);
    }

    @ExceptionHandler(AppException.class)
    public ResponseEntity<@NonNull ApiError> handleAppException(AppException ex, HttpServletRequest req) {
        ErrorStatus status = ex.getErrorStatus();
        return this.buildErrorResponse(status.getStatus(), status.getMessage(), req);
    }
}
