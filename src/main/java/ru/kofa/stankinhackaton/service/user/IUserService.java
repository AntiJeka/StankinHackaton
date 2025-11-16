package ru.kofa.stankinhackaton.service.user;

import ru.kofa.stankinhackaton.model.User;
import ru.kofa.stankinhackaton.request.RegistrationRequest;
import ru.kofa.stankinhackaton.request.UserUpdateRequest;

public interface IUserService {
    User createUser(RegistrationRequest request);
    User getUserByUsername(String name);
    User updateUser(UserUpdateRequest request, Long id);
    void deleteUserById(Long id);

    User getAuthenticatedUser();
}
