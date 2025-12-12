package dhkthn.identityservice.service;

import com.nimbusds.jose.JOSEException;
import dhkthn.identityservice.dto.request.SignInRequest;
import dhkthn.identityservice.dto.request.SignUpRequest;
import dhkthn.identityservice.dto.request.UserInsertRequest;
import dhkthn.identityservice.dto.response.TokenPair;
import dhkthn.identityservice.dto.response.UserAndToken;
import dhkthn.identityservice.entity.Status;
import dhkthn.identityservice.entity.User;
import dhkthn.identityservice.exception.AppException;
import dhkthn.identityservice.exception.ErrorStatus;
import dhkthn.identityservice.utils.IJwtUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.text.ParseException;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class AuthService implements IAuthService{
    private final IUserService userService;
    private final IJwtUtils jwtUtils;
    private final PasswordEncoder encoder;

    @Override
    public void signUp(SignUpRequest request) {
        if(this.userService.checkUserExist(request.username()) || this.userService.checkUserExist(request.email()))
            throw new AppException(ErrorStatus.USER_EXISTED);
    }

    @Override
    public User verify(String token) {
        try{
            if (this.jwtUtils.validateSignUpToken(token)){
                UserInsertRequest user = this.jwtUtils.buildUserFromToken(token);
                return this.userService.insertUser(user);
            }
        } catch (ParseException e) {
            throw new RuntimeException(e);
        } catch (JOSEException e) {
            throw new AppException(ErrorStatus.INVALID_TOKEN);
        }
        return null;
    }

    @Override
    public TokenPair signIn(SignInRequest request) {
        User user = this.userService.getUserByUsernameOrEmail(request.username());

        if(!this.encoder.matches(request.password(), user.getPassword()))
            throw new AppException(ErrorStatus.INVALID_CREDENTIALS);

        if(user.getStatus() == Status.INACTIVE || user.getStatus() == Status.LOCK){
            throw new AppException(ErrorStatus.USER_INVALID);
        }

        try {
            return TokenPair.builder()
                    .accessToken(this.jwtUtils.generateAccessToken(user))
                    .refreshToken(this.jwtUtils.generateRefreshToken(user))
                    .build();
        } catch (JOSEException e) {
            throw new AppException(ErrorStatus.INVALID_TOKEN);
        }
    }

    @Override
    public User resetPassword(String newPassword, String token) {
        try{
            if(this.jwtUtils.validateForgetPasswordToken(token)){
                UUID userId = this.jwtUtils.getUserId(token);
                this.jwtUtils.revoke(token);
                return userService.resetPassword(userId, newPassword);
            }
        } catch (JOSEException | ParseException e) {
            throw new AppException(ErrorStatus.INVALID_TOKEN);
        }
        return null;
    }

    @Override
    public UserAndToken forgetPassword(String username) {
        User user = this.userService.getUserByUsernameOrEmail(username);
        if(user != null){
            try {
                return UserAndToken.builder()
                        .token(this.jwtUtils.generateForgetPasswordToken(user))
                        .user(user)
                        .build();
            } catch (JOSEException e) {
                throw new AppException(ErrorStatus.INVALID_TOKEN);
            }
        }
        return null;
    }

    @Override
    public TokenPair refresh(String refreshToken) {
        try {
            if(this.jwtUtils.validateRefreshToken(refreshToken)){
                UUID idOfOwnerRefreshToken = this.jwtUtils.getUserId(refreshToken);
                this.jwtUtils.revoke(refreshToken);
                User user = this.userService.getUserById(idOfOwnerRefreshToken);
                return TokenPair.builder()
                        .refreshToken(this.jwtUtils.generateRefreshToken(user))
                        .accessToken(this.jwtUtils.generateAccessToken(user))
                        .build();
            }
        } catch (ParseException e) {
            log.error("Error when refreshing token", e);
            throw new AppException(ErrorStatus.TOKEN_INTERNAL_SERVER_ERROR);
        } catch (JOSEException e) {
            log.error("Error when refreshing token", e);
            throw new AppException(ErrorStatus.INTERNAL_ERROR);
        }

        return null;
    }

    @Override
    public void signOut(String accessToken, String refreshToken){
        try {
            this.jwtUtils.revoke(accessToken);
            this.jwtUtils.revoke(refreshToken);
        } catch (JOSEException | ParseException e) {
            throw new AppException(ErrorStatus.INVALID_TOKEN);
        }
    }
}
