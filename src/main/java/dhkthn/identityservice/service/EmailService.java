package dhkthn.identityservice.service;

import com.nimbusds.jose.JOSEException;
import dhkthn.identityservice.dto.request.SignUpRequest;
import dhkthn.identityservice.exception.AppException;
import dhkthn.identityservice.exception.ErrorStatus;
import dhkthn.identityservice.utils.EmailTemplateBuilder;
import dhkthn.identityservice.utils.IJwtUtils;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class EmailService implements IEmailService{
    private final EmailTemplateBuilder emailTemplateBuilder;
    private final JavaMailSender mailSender;
    private final IJwtUtils jwtUtils;

    @Value("${application.host}")
    private String HOST;
    @Value("${server.port}")
    private int PORT;
    @Value("${application.api-endpoint.verify}")
    private String VERIFY_ENDPOINT;
    @Value("${application.api-endpoint.reset-password}")
    private String RESET_PASSWORD_ENDPOINT;
    @Value("${application.api-endpoint.issuer}")
    private String ISSUER;

    private String buildLink(String token){
        return "http://" + this.HOST + ":" + this.PORT + "/" + this.VERIFY_ENDPOINT + token;
    }

    @Override
    public void sendVerificationEmail(SignUpRequest request) {
        try {
            String subject = "Verify your email";
            String linkVerify = this.buildLink(this.jwtUtils.generateSignUpToken(request));
            String content = this.emailTemplateBuilder.buildVerificationEmail(request.username(), linkVerify, this.ISSUER);

            MimeMessage message = mailSender.createMimeMessage();

            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");

            helper.setTo(request.email());
            helper.setSubject(subject);
            helper.setText(content, true);

            mailSender.send(message);

        } catch (JOSEException e) {
            log.error("Failed to generate SignUp Token: {}", e.getMessage(), e);
            throw new AppException(ErrorStatus.TOKEN_INTERNAL_SERVER_ERROR);
        } catch (MessagingException e) {
            log.error("Failed to send verification email to {}: {}", request.email(), e.getMessage(), e);
            throw new AppException(ErrorStatus.EMAIL_SEND_FAILED);
        }
    }

    @Override
    public void sendResetPasswordMail() {

    }
}
