package dhkthn.identityservice.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record SignInRequest (
        @NotBlank(message = "Username can not be blank")
        @Size(min = 5, message = "Username or email must be at least 5 character")
        String username,
        @NotBlank(message = "Password can not be blank")
        @Size(min = 5, message = "Password must be at least 5 characters long")
        String password
){
}
