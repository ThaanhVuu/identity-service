package dhkthn.identityservice.exception;

import lombok.Getter;

@Getter
public class AppException extends RuntimeException{
    private final ErrorStatus errorStatus;

    public AppException(ErrorStatus errorStatus) {
        super(errorStatus.getMessage());
        this.errorStatus = errorStatus;
    }
}
