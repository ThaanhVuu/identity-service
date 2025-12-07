package dhkthn.identityservice.utils;

import org.springframework.stereotype.Component;

@Component
public class EmailTemplateBuilder {

    public String buildVerificationEmail(String fullName, String verifyLink, String issuer) {
        return """
                <div style="font-family: Arial, sans-serif; padding: 20px;">
                    <h2>Xin chào %s,</h2>
                    <p>Cảm ơn bạn đã đăng ký tài khoản.</p>
                    <p>Vui lòng nhấn vào nút dưới đây để xác minh email:</p>

                    <a href="%s" style="
                        display: inline-block;
                        padding: 10px 20px;
                        background-color: #4CAF50;
                        color: white;
                        text-decoration: none;
                        border-radius: 5px;
                        margin: 20px 0;
                    ">Xác minh tài khoản</a>

                    <p>Nếu bạn không yêu cầu đăng ký, vui lòng bỏ qua email này.</p>
                    <br>
                    <p>Trân trọng,<br/>%s</p>
                </div>
                """.formatted(fullName, verifyLink, issuer);
    }

    public String buildResetPasswordEmail(String fullName, String resetPasswordLink, String issuer) {
        return """
                <div style="font-family: Arial, sans-serif; padding: 20px;">
                    <h2>Xin chào %s,</h2>
                    <p>Bạn đã yêu cầu đặt lại mật khẩu.</p>
                    <p>Vui lòng nhấn vào nút dưới đây để đặt lại mật khẩu của bạn:</p>

                    <a href="%s" style="
                        display: inline-block;
                        padding: 10px 20px;
                        background-color: #4CAF50;
                        color: white;
                        text-decoration: none;
                        border-radius: 5px;
                        margin: 20px 0;
                    ">Xác minh tài khoản</a>

                    <p>Nếu bạn không yêu cầu đặt lại mật khẩu, vui lòng bỏ qua email này.</p>
                    <br>
                    <p>Trân trọng,<br/>%s</p>
                </div>
                """.formatted(fullName, resetPasswordLink, issuer);
    }
}
