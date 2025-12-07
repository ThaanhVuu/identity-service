package dhkthn.identityservice.config;

import dhkthn.identityservice.entity.Role;
import dhkthn.identityservice.entity.Status;
import dhkthn.identityservice.entity.User;
import dhkthn.identityservice.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.nio.charset.StandardCharsets;

@Configuration
@RequiredArgsConstructor
public class AppConfig implements CommandLineRunner {
    @Value("${jwt.secret-key}")
    private String SECRET_KEY;

    private final UserRepository rp;

    @Bean
    public PasswordEncoder passwordEncoder(){
        return new BCryptPasswordEncoder();
    }

    @Bean
    public byte[] getBytesOfSecretKey(){
        return this.SECRET_KEY.getBytes(StandardCharsets.UTF_8);
    }

    @SuppressWarnings("NullableProblems")
    @Override
    public void run(String... args) {
        if(!this.rp.existsUserByEmail("admin@admin.com") && !rp.existsUserByUsername("admin")){
            this.rp.save(User.builder()
                    .email("admin@admin.com")
                    .username("admin")
                    .password(this.passwordEncoder().encode("admin"))
                    .role(Role.ADMIN)
                    .status(Status.ACTIVE)
                    .build());
        }
    }
}
