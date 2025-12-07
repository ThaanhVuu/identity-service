package dhkthn.identityservice.service;

import dhkthn.identityservice.dto.request.SignUpRequest;
import dhkthn.identityservice.entity.User;

public interface IAuthService {
    void signUp(SignUpRequest request);
    User verify(String token);
}
