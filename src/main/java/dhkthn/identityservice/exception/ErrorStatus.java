package dhkthn.identityservice.exception;

import lombok.AllArgsConstructor;
import lombok.Getter;
import org.springframework.http.HttpStatus;

@Getter @AllArgsConstructor
public enum ErrorStatus {
    //user
    USER_NOT_FOUND("User not found", HttpStatus.NOT_FOUND),
    USER_EXISTED("User existed", HttpStatus.CONFLICT),
    USER_INVALID("User is inactive or block", HttpStatus.FORBIDDEN),

    //auth
    INSUFFICIENT("Insufficient resource access privileges", HttpStatus.UNAUTHORIZED),
    INVALID_CREDENTIALS("Invalid credential", HttpStatus.UNAUTHORIZED),
    INVALID_TOKEN("Invalid token signature or format.", HttpStatus.UNAUTHORIZED),
    TOKEN_INTERNAL_SERVER_ERROR("An internal error occurred while processing the token.", HttpStatus.INTERNAL_SERVER_ERROR),

    //email
    EMAIL_SEND_FAILED("Failed to send email", HttpStatus.INTERNAL_SERVER_ERROR),
    EMAIL_TEMPLATE_ERROR("Email template error", HttpStatus.INTERNAL_SERVER_ERROR),

    //utils
    MESSAGING_FAILED("Failed to send the email due to an internal server or connection error.",
            HttpStatus.INTERNAL_SERVER_ERROR),

    INTERNAL_ERROR("Internal server error", HttpStatus.INTERNAL_SERVER_ERROR);

    private final String message;
    private final HttpStatus status;

}
