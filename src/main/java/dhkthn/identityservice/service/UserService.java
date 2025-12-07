package dhkthn.identityservice.service;

import dhkthn.identityservice.dto.request.UserInsertRequest;
import dhkthn.identityservice.dto.request.UserUpdateRequest;
import dhkthn.identityservice.dto.response.PageResponse;
import dhkthn.identityservice.entity.Role;
import dhkthn.identityservice.entity.Status;
import dhkthn.identityservice.entity.User;
import dhkthn.identityservice.exception.AppException;
import dhkthn.identityservice.exception.ErrorStatus;
import dhkthn.identityservice.repository.UserRepository;
import dhkthn.identityservice.repository.UserSpecification;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class UserService implements IUserService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public User insertUser(UserInsertRequest request) {
        if (this.checkUserExist(request.username()) || this.checkUserExist(request.email()))
            throw new AppException(ErrorStatus.USER_EXISTED);

        return userRepository.save(
                User.builder()
                .username(request.username())
                .email(request.email())
                .password(this.passwordEncoder.encode(request.password()))
                .role(request.role())
                .status(request.status())
                .build()
        );
    }

    @Override
    public PageResponse<User> getUsers(
            String keyword,
            Status status,
            Role role,
            int pageNumber,
            int pageSize,
            String sortBy,
            String sortType
    ) {
        if (!List.of("fullName", "createdAt", "username", "email").contains(sortBy))
            sortBy = "createdAt";

        Sort.Direction sortDir =
                sortType.equalsIgnoreCase("desc") ? Sort.Direction.DESC : Sort.Direction.ASC;

        Pageable pageable = PageRequest.of(pageNumber, pageSize, Sort.by(sortDir, sortBy));

        Specification<@NonNull User> spec = Specification.allOf(
                UserSpecification.keyword(keyword),
                UserSpecification.role(role),
                UserSpecification.status(status)
        );

        var pageData = this.userRepository.findAll(spec, pageable);

        return PageResponse.from(pageData);
    }

    @Override
    public User getUserById(UUID uuid) {
        return this.userRepository.findById(uuid)
                .orElseThrow(() -> new AppException(ErrorStatus.USER_NOT_FOUND));
    }

    @Override
    public User getUserByUsernameOrEmail(String username) {
        Optional<User> result = isEmail(username)
                ? this.userRepository.findByEmail(username)
                : this.userRepository.findByUsername(username);

        return result.orElseThrow(() -> new AppException(ErrorStatus.USER_NOT_FOUND));
    }

    @Override
    public User updateUser(UserUpdateRequest request) {
        User user = this.getUserById(request.uuid());

        user.setUsername(request.username());
        user.setEmail(request.email());
        user.setPassword(this.passwordEncoder.encode(request.password()));
        user.setRole(request.role());
        user.setStatus(request.status());

        return this.userRepository.save(user);
    }

    @Override
    public User resetPassword(UUID uuid, String newPassword) {
        User user = this.getUserById(uuid);
        user.setPassword(this.passwordEncoder.encode(newPassword));
        return user;
    }

    @Override
    public void deleteUser(UUID uuid) {
        this.userRepository.delete(this.getUserById(uuid));
    }

    @Override
    public boolean checkUserExist(String username) {
        return this.isEmail(username)
                ? this.userRepository.existsUserByEmail(username)
                : this.userRepository.existsUserByUsername(username);
    }

    private boolean isEmail(String username) {
        String regex = "^[\\w._%+-]+@\\w+\\.[A-Za-z]{2,}$";
        return username.matches(regex);
    }
}
