package dhkthn.identityservice.dto.request;

import dhkthn.identityservice.entity.Role;
import dhkthn.identityservice.entity.Status;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.util.UUID;

public record UserUpdateRequest(
        @NotBlank
        UUID uuid,
        @NotBlank(message = "Username must not be empty")
        @Size(min = 5, message = "Username must be at least 5 characters long")
        String username,

        @NotBlank(message = "Email must not be empty")
        @Size(min = 10, message = "Email must be at least 10 characters long")
        @Email(message = "Email format is invalid")
        String email,

        @NotBlank(message = "Password must not be empty")
        @Size(min = 5, message = "Password must be at least 5 characters long")
        String password,

        Role role,
        Status status
) {
}
