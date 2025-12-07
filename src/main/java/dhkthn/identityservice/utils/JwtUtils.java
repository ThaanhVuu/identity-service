package dhkthn.identityservice.utils;

import com.nimbusds.jose.JOSEException;
import com.nimbusds.jose.JWSAlgorithm;
import com.nimbusds.jose.JWSHeader;
import com.nimbusds.jose.crypto.MACSigner;
import com.nimbusds.jose.crypto.MACVerifier;
import com.nimbusds.jwt.JWTClaimsSet;
import com.nimbusds.jwt.SignedJWT;
import dhkthn.identityservice.dto.request.SignUpRequest;
import dhkthn.identityservice.dto.request.UserInsertRequest;
import dhkthn.identityservice.entity.Role;
import dhkthn.identityservice.entity.Status;
import dhkthn.identityservice.entity.User;
import dhkthn.identityservice.exception.AppException;
import dhkthn.identityservice.exception.ErrorStatus;
import dhkthn.identityservice.repository.BlackTokenRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.text.ParseException;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Date;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;

@Component
@RequiredArgsConstructor
public class JwtUtils implements IJwtUtils {
    private final byte[] getBytesOfSecretKey;
    private final BlackTokenRepository blackTokenRepository;

    @Value("${jwt.issuer}")
    private String ISSUER;

    @Value("${jwt.valid-duration}")
    private int ACCESS_EXP;

    private boolean isExpired(SignedJWT signedJWT) throws ParseException {
        return signedJWT.getJWTClaimsSet().getExpirationTime().before(new Date());
    }

    private SignedJWT parseAndVerifyToken(String token) throws ParseException, JOSEException {
        SignedJWT signedJWT = SignedJWT.parse(token);

        if (!signedJWT.verify(new MACVerifier(this.getBytesOfSecretKey)))
            throw new AppException(ErrorStatus.INVALID_TOKEN);

        return signedJWT;
    }

    private boolean validateToken(String token, TokenType type) throws ParseException, JOSEException {
        SignedJWT signedJWT = this.parseAndVerifyToken(token);

        if (!type.name().equals(signedJWT.getJWTClaimsSet().getClaimAsString("type"))) return false;

        if (this.isExpired(signedJWT)) return false;

        return !this.blackTokenRepository.existsById(UUID.fromString(signedJWT.getJWTClaimsSet().getJWTID()));
    }

    private JWTClaimsSet buildClaimset(Map<String, Object> customClaim, TokenType type, int expSeconds) {
        Instant now = Instant.now();
        JWTClaimsSet.Builder builder = new JWTClaimsSet.Builder()
                .jwtID(UUID.randomUUID().toString())
                .issueTime(Date.from(now))
                .expirationTime(Date.from(now.plus(expSeconds, ChronoUnit.SECONDS)))
                .issuer(this.ISSUER)
                .claim("type", type.name());

        customClaim.forEach(builder::claim);

        return builder.build();
    }

    private SignedJWT signedJWT(JWTClaimsSet jwtClaimsSet) throws JOSEException {
        SignedJWT signedJWT = new SignedJWT(new JWSHeader(JWSAlgorithm.HS256), jwtClaimsSet);
        signedJWT.sign(new MACSigner(this.getBytesOfSecretKey));
        return signedJWT;
    }

    private String generateToken(Map<String, Object> customClaimset, TokenType type, int expSeconds) throws JOSEException {
        JWTClaimsSet jwtClaimsSet = this.buildClaimset(customClaimset, type, expSeconds);
        SignedJWT signedJWT = this.signedJWT(jwtClaimsSet);
        return signedJWT.serialize();
    }

    @Override
    public String generateSignUpToken(SignUpRequest request) throws JOSEException {
        Map<String, Object> build = Map.of(
                "email", request.email(),
                "username", request.username(),
                "password", Objects.requireNonNull(request.password())
        );

        return generateToken(build, TokenType.SIGN_UP, this.ACCESS_EXP);
    }

    @Override
    public boolean validateSignUpToken(String token) throws ParseException, JOSEException {
        return validateToken(token, TokenType.SIGN_UP);
    }

    @Override
    public UserInsertRequest buildUserFromToken(String token) throws ParseException {
        SignedJWT signedJWT = SignedJWT.parse(token);
        return UserInsertRequest.builder()
                .email(signedJWT.getJWTClaimsSet().getClaimAsString("email"))
                .username(signedJWT.getJWTClaimsSet().getClaimAsString("username"))
                .password(signedJWT.getJWTClaimsSet().getClaimAsString("password"))
                .role(Role.USER)
                .status(Status.ACTIVE)
                .build();
    }
}
