package dhkthn.identityservice.repository;

import dhkthn.identityservice.entity.User;
import lombok.NonNull;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface UserRepository extends JpaRepository<@NonNull User,@NonNull UUID> {
    Page<@NonNull User> findAll(Specification<@NonNull User> spec, Pageable pageable);

    Optional<User> findByEmail(String email);

    Optional<User> findByUsername(String username);

    boolean existsUserByEmail(String email);

    boolean existsUserByUsername(String username);
}
