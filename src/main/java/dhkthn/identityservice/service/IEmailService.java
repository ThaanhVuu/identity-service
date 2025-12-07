package dhkthn.identityservice.service;

import dhkthn.identityservice.dto.request.SignUpRequest;

public interface IEmailService {
    void sendVerificationEmail(SignUpRequest request);
    void sendResetPasswordMail();
}
