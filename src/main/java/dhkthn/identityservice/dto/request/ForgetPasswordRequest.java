package dhkthn.identityservice.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ForgetPasswordRequest (
        @NotBlank(message = "Username can not be blank")
        @Size(min = 5, message = "Username or email must be at least 5 character")
        String username
){
}
