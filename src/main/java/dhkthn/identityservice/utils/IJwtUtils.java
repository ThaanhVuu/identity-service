package dhkthn.identityservice.utils;

import com.nimbusds.jose.JOSEException;
import dhkthn.identityservice.dto.request.SignUpRequest;
import dhkthn.identityservice.dto.request.UserInsertRequest;
import dhkthn.identityservice.entity.User;

import java.text.ParseException;

public interface IJwtUtils {
    String generateSignUpToken(SignUpRequest request) throws JOSEException;
    boolean validateSignUpToken(String token) throws ParseException, JOSEException;
    UserInsertRequest buildUserFromToken(String token) throws ParseException;
}
