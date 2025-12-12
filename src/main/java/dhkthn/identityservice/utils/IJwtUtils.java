package dhkthn.identityservice.utils;

import com.nimbusds.jose.JOSEException;
import dhkthn.identityservice.dto.request.SignUpRequest;
import dhkthn.identityservice.dto.request.UserInsertRequest;
import dhkthn.identityservice.entity.User;

import java.text.ParseException;
import java.util.UUID;

public interface IJwtUtils {
    String generateSignUpToken(SignUpRequest request) throws JOSEException;
    String generateAccessToken(User request) throws JOSEException;
    String generateRefreshToken(User user) throws JOSEException;
    String generateForgetPasswordToken(User user) throws JOSEException;
    boolean validateForgetPasswordToken(String token) throws ParseException, JOSEException;
    boolean validateAccessToken(String token) throws ParseException, JOSEException;
    boolean validateSignUpToken(String token) throws ParseException, JOSEException;
    boolean validateRefreshToken(String token) throws ParseException, JOSEException;
    UUID getUserId(String token) throws ParseException, JOSEException;
    void revoke(String token) throws ParseException, JOSEException;
    UserInsertRequest buildUserFromToken(String token) throws ParseException, JOSEException;
}
