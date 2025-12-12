package dhkthn.identityservice.exception;

import dhkthn.identityservice.dto.response.ApiError;
import jakarta.servlet.http.HttpServletRequest;
import lombok.NonNull;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

import java.nio.file.AccessDeniedException;
import java.time.LocalDateTime;

@ControllerAdvice
public class GlobalExceptionHandler {
    private ResponseEntity<@NonNull ApiError> buildErrorResponse(HttpStatus status, String message, HttpServletRequest req) {
        ApiError apiError = ApiError.builder()
                .timestamp(LocalDateTime.now())
                .status(status.value())
                .error(status.getReasonPhrase())
                .message(message)
                .path(req.getRequestURI())
                .build();

        return ResponseEntity.status(status).body(apiError);
    }

    @ExceptionHandler(AppException.class)
    public ResponseEntity<@NonNull ApiError> handleAppException(AppException ex, HttpServletRequest req) {
        ErrorStatus status = ex.getErrorStatus();
        return this.buildErrorResponse(status.getStatus(), status.getMessage(), req);
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<@NonNull ApiError> handleAccessDeniedException(AccessDeniedException e, HttpServletRequest req){
        return this.buildErrorResponse(ErrorStatus.INSUFFICIENT.getStatus(), ErrorStatus.INSUFFICIENT.getMessage(), req);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<@NonNull ApiError> handleMethodArgumentNotValidException
            (MethodArgumentNotValidException ex, HttpServletRequest request)
    {
        String message = ex.getFieldError() != null
                ? ex.getFieldError().getDefaultMessage()
                : ex.getMessage();

        return this.buildErrorResponse(HttpStatus.BAD_REQUEST, message, request);
    }
}
