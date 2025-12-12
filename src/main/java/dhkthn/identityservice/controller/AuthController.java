package dhkthn.identityservice.controller;

import dhkthn.identityservice.dto.request.ForgetPasswordRequest;
import dhkthn.identityservice.dto.request.ResetPasswordRequest;
import dhkthn.identityservice.dto.request.SignInRequest;
import dhkthn.identityservice.dto.request.SignUpRequest;
import dhkthn.identityservice.dto.response.ApiResponse;
import dhkthn.identityservice.dto.response.TokenPair;
import dhkthn.identityservice.dto.response.UserAndToken;
import dhkthn.identityservice.entity.User;
import dhkthn.identityservice.service.AuthService;
import dhkthn.identityservice.service.EmailService;
import jakarta.validation.Valid;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequestMapping("api/v1/auth")
@RequiredArgsConstructor
public class AuthController {
    private final EmailService emailService;
    private final AuthService authService;

    @Value("${jwt.refresh-duration}")
    private int REFRESH_EXP;

    private static final String REFRESH_TOKEN_COOKIE_NAME = "AN_NGUYEN_HOME_REFRESH_TOKEN";

    private ResponseCookie createCookie(String value, long maxAge) {
        return ResponseCookie.from(REFRESH_TOKEN_COOKIE_NAME, value)
                .httpOnly(true)
                .secure(false)
                .path("/")
                .maxAge(maxAge)
                .sameSite("Lax")
                .build();
    }

    @PostMapping("/sign-up")
    ResponseEntity<@NonNull ApiResponse<Void>> signUp(@Valid @RequestBody SignUpRequest request) {
        this.authService.signUp(request);
        this.emailService.sendVerificationEmail(request);
        return ResponseEntity.ok(new ApiResponse<>("Sign up success!"));
    }

    @GetMapping("/verify")
    ResponseEntity<@NonNull ApiResponse<User>> verify(@RequestParam String token) {
        return ResponseEntity.ok(new ApiResponse<>("Verify success!", this.authService.verify(token)));
    }

    @PostMapping("sign-in")
    ResponseEntity<@NonNull ApiResponse<String>> signIn(@Valid @RequestBody SignInRequest request) {
        TokenPair tokenPair = this.authService.signIn(request);

        ResponseCookie refreshToken = this.createCookie(tokenPair.refreshToken(), this.REFRESH_EXP);

        return ResponseEntity.ok()
                .header(HttpHeaders.SET_COOKIE, refreshToken.toString())
                .body(new ApiResponse<>("Sign in success!", tokenPair.accessToken()));
    }

    @PostMapping("/refresh")
    ResponseEntity<@NonNull ApiResponse<String>> refresh(
            @CookieValue(name = REFRESH_TOKEN_COOKIE_NAME, required = false) String refreshToken
    ){
        if (refreshToken == null || refreshToken.isBlank()) {
            return ResponseEntity.status(401)
                    .body(new ApiResponse<>("Missing refresh token"));
        }

        TokenPair tokenPair = authService.refresh(refreshToken);

        ResponseCookie cookie = createCookie(tokenPair.refreshToken(), this.REFRESH_EXP);

        return ResponseEntity.ok()
                .header(HttpHeaders.SET_COOKIE, cookie.toString())
                .body(new ApiResponse<>("Refresh session success!", tokenPair.accessToken()));
    }

    @PostMapping("/sign-out")
    ResponseEntity<@NonNull ApiResponse<Void>> signout(
            @RequestHeader(name = HttpHeaders.AUTHORIZATION, required = false) String authHeader,
            @CookieValue(name = REFRESH_TOKEN_COOKIE_NAME, required = false) String refreshToken
            )
    {
        String accessToken = null;
        if (StringUtils.hasText(authHeader) && authHeader.startsWith("Bearer ")) {
            accessToken = authHeader.substring(7);
        }

        if (refreshToken != null || accessToken != null)
            this.authService.signOut(accessToken, refreshToken);


        ResponseCookie cleanCookie = createCookie("", 0);

        return ResponseEntity.ok()
                .header(HttpHeaders.SET_COOKIE, cleanCookie.toString())
                .body(new ApiResponse<>("Sign out success!"));
    }

    @PostMapping("forget-password")
    ResponseEntity<@NonNull ApiResponse<Void>> forgetPassword(
            @Valid @RequestBody ForgetPasswordRequest forgetPasswordRequest
    ){
        String username = forgetPasswordRequest.username();
        UserAndToken userAndToken = this.authService.forgetPassword(username);
        this.emailService.sendResetPasswordMail(userAndToken);
        return ResponseEntity.ok(new ApiResponse<>("Please check your email to verify"));
    }

    @GetMapping("/reset-password")
    ResponseEntity<@NonNull ApiResponse<User>> resetPassword(
            @RequestParam String token,
            @RequestBody ResetPasswordRequest request
    ){
        User user = this.authService.resetPassword(request.newPassword(), token);
        return ResponseEntity.ok(new ApiResponse<>("Reset password success!", user));
    }
}
