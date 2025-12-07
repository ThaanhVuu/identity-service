package dhkthn.identityservice.controller;

import dhkthn.identityservice.dto.request.SignUpRequest;
import dhkthn.identityservice.dto.response.ApiResponse;
import dhkthn.identityservice.entity.User;
import dhkthn.identityservice.service.AuthService;
import dhkthn.identityservice.service.EmailService;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("api/v1/auth")
@RequiredArgsConstructor
public class AuthController {
    private final EmailService emailService;
    private final AuthService authService;

    @PostMapping("/sign-up")
    ResponseEntity<@NonNull ApiResponse<Void>> signUp(@RequestBody SignUpRequest request){
        this.authService.signUp(request);
        this.emailService.sendVerificationEmail(request);
        return ResponseEntity.ok(new ApiResponse<>("Sign up success!"));
    }

    @GetMapping("/verify")
    ResponseEntity<@NonNull ApiResponse<User>> verify(@RequestParam String token){
        return ResponseEntity.ok(new ApiResponse<>("Verify success!", authService.verify(token)));
    }
}
