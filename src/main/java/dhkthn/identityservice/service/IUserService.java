package dhkthn.identityservice.service;

import dhkthn.identityservice.dto.request.UserInsertRequest;
import dhkthn.identityservice.dto.request.UserUpdateRequest;
import dhkthn.identityservice.dto.response.PageResponse;
import dhkthn.identityservice.entity.Role;
import dhkthn.identityservice.entity.Status;
import dhkthn.identityservice.entity.User;

import java.util.UUID;

public interface IUserService {
    User insertUser(UserInsertRequest request);
    PageResponse<User> getUsers(String keyword, Status status, Role role, int pageNumber, int pageSize, String sortBy, String sortType);
    User getUserById(UUID uuid);
    User getUserByUsernameOrEmail(String username);
    User updateUser(UserUpdateRequest request);
    User resetPassword(UUID uuid, String newPassword);
    void deleteUser(UUID uuid);
    boolean checkUserExist(String username);
}
