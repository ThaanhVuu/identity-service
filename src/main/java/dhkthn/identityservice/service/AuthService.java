package dhkthn.identityservice.service;

import com.nimbusds.jose.JOSEException;
import dhkthn.identityservice.dto.request.SignUpRequest;
import dhkthn.identityservice.dto.request.UserInsertRequest;
import dhkthn.identityservice.entity.User;
import dhkthn.identityservice.exception.AppException;
import dhkthn.identityservice.exception.ErrorStatus;
import dhkthn.identityservice.utils.IJwtUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.text.ParseException;

@Service
@RequiredArgsConstructor
public class AuthService implements IAuthService{
    private final IUserService userService;
    private final IJwtUtils jwtUtils;

    @Override
    public void signUp(SignUpRequest request) {
        if(this.userService.checkUserExist(request.username()) || this.userService.checkUserExist(request.email()))
            throw new AppException(ErrorStatus.USER_EXISTED);
    }

    @Override
    public User verify(String token) {
        try{
            if (jwtUtils.validateSignUpToken(token)){
                UserInsertRequest user = jwtUtils.buildUserFromToken(token);
                return userService.insertUser(user);
            }
        } catch (ParseException e) {
            throw new RuntimeException(e);
        } catch (JOSEException e) {
            throw new AppException(ErrorStatus.INVALID_TOKEN);
        }
        return null;
    }
}
