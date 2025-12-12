package dhkthn.identityservice.service;

import dhkthn.identityservice.dto.request.SignUpRequest;
import dhkthn.identityservice.dto.response.UserAndToken;

public interface IEmailService {
    void sendVerificationEmail(SignUpRequest request);
    void sendResetPasswordMail(UserAndToken userAndToken);
}
