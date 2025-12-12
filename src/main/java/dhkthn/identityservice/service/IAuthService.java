package dhkthn.identityservice.service;

import com.nimbusds.jose.JOSEException;
import dhkthn.identityservice.dto.request.SignInRequest;
import dhkthn.identityservice.dto.request.SignUpRequest;
import dhkthn.identityservice.dto.response.TokenPair;
import dhkthn.identityservice.dto.response.UserAndToken;
import dhkthn.identityservice.entity.User;

import java.text.ParseException;

public interface IAuthService {
    void signUp(SignUpRequest request);
    User verify(String token);
    TokenPair signIn(SignInRequest request);
    User resetPassword(String newPassword, String token);
    UserAndToken forgetPassword(String username);
    TokenPair refresh(String token);
    void signOut(String accessToken, String refreshToken) throws ParseException, JOSEException;
}
