package ru.lukesv.gradeup.learning.app.services;

import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import ru.lukesv.gradeup.learning.app.dtos.service.UserDTO;
import ru.lukesv.gradeup.learning.app.models.User;
import ru.lukesv.gradeup.learning.app.repositories.postgres.UserRepository;

/** Сервис для работы с пользователями. */
@Service
@RequiredArgsConstructor(access = AccessLevel.PACKAGE)
public class UserService {
  // region Dependencies

  private final UserRepository userRepository;

  // endregion
  // region Public

  /**
   * Возвращает существующего или создаёт нового пользователя с указанным ID на стороне OAuth
   * провайдера.
   *
   * @param oAuthUserId ID пользователя на стороне OAuth провайдера.
   * @return Созданный пользователь.
   */
  public UserDTO getOrCreateByOAuthUserId(String oAuthUserId) {
    User user =
        this.userRepository
            .getByOAuthUserId(oAuthUserId)
            .orElseGet(() -> this.userRepository.create(oAuthUserId));
    return UserDTO.of(user);
  }

  // endregion
}
