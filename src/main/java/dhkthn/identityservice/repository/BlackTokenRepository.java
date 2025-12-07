package dhkthn.identityservice.repository;

import dhkthn.identityservice.entity.BlackToken;
import lombok.NonNull;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface BlackTokenRepository extends JpaRepository<@NonNull BlackToken, @NonNull UUID> {
}
