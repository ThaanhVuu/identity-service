package dhkthn.identityservice.controller;

import dhkthn.identityservice.dto.request.UserInsertRequest;
import dhkthn.identityservice.dto.request.UserUpdateRequest;
import dhkthn.identityservice.dto.response.ApiResponse;
import dhkthn.identityservice.dto.response.PageResponse;
import dhkthn.identityservice.entity.Role;
import dhkthn.identityservice.entity.Status;
import dhkthn.identityservice.entity.User;
import dhkthn.identityservice.service.IUserService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/users")
@RequiredArgsConstructor
@Validated
public class UserController {
    private final IUserService userService;

    @PostMapping
    public ResponseEntity<@NonNull ApiResponse<User>> insertUser(@Valid @RequestBody UserInsertRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(
                new ApiResponse<>("Insert user success", this.userService.insertUser(req))
        );
    }

    @GetMapping
    public ResponseEntity<@NonNull ApiResponse<PageResponse<User>>> getUsers(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Status status,
            @RequestParam(required = false) Role role,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "desc") String sortType
    ) {
        return ResponseEntity.ok(
                new ApiResponse<>("Get users success!", this.userService.getUsers(keyword, status, role, page, size, sortBy, sortType))
        );
    }

    @GetMapping("/{id}")
    public ResponseEntity<@NonNull ApiResponse<User>> getUserById(@PathVariable UUID id) {
        return ResponseEntity.ok(
                new ApiResponse<>("Get user success!", this.userService.getUserById(id))
        );
    }

    @GetMapping("/find-user")
    public ResponseEntity<@NonNull ApiResponse<User>> getUserByUsernameOrEmail(@RequestParam String username){
        return ResponseEntity.ok(
                new ApiResponse<>("Get user success!", this.userService.getUserByUsernameOrEmail(username))
        );
    }

    @PutMapping
    public ResponseEntity<@NonNull ApiResponse<User>> updateUser(
            @Valid @RequestBody UserUpdateRequest req
    ) {
        return ResponseEntity.ok(
                new ApiResponse<>("Update user success!", this.userService.updateUser(req))
        );
    }

    @PutMapping("reset-password/{uuid}")
    public ResponseEntity<@NonNull ApiResponse<User>> resetPassword(@PathVariable UUID uuid,
                                                       @NotBlank(message = "New password cannot be empty")
                                                       @Size(min = 5, message = "Password must be at least 5 characters long")
                                                       String newPassword){
        return ResponseEntity.ok(
                new ApiResponse<>("Reset password success!", this.userService.resetPassword(uuid, newPassword))
        );
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<@NonNull ApiResponse<Void>> deleteUser(@PathVariable UUID id) {
        this.userService.deleteUser(id);
        return ResponseEntity.ok(
          new ApiResponse<>("Delete user success!")
        );
    }
}
