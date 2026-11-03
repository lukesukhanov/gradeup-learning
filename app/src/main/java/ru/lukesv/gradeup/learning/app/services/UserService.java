package ru.lukesv.gradeup.learning.app.services;

import java.util.Optional;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;
import ru.lukesv.gradeup.learning.app.dtos.service.UserDTO;
import ru.lukesv.gradeup.learning.app.models.User;
import ru.lukesv.gradeup.learning.app.repositories.postgres.UserRepository;

/** Сервис для работы с пользователями. */
@Repository
@RequiredArgsConstructor(access = AccessLevel.PACKAGE)
public class UserService {
  // region Dependencies

  private final UserRepository userRepository;

  // endregion
  // region Public

  /**
   * Создаёт пользователя с указанным ID на стороне OAuth провайдера.
   *
   * @param oAuthUserId ID пользователя на стороне OAuth провайдера.
   * @return Созданный пользователь.
   */
  public UserDTO create(String oAuthUserId) {
    User user = this.userRepository.create(oAuthUserId);
    return UserDTO.of(user);
  }

  /**
   * Возвращает пользователя по ID на стороне OAuth провайдера.
   *
   * @param oAuthUserId ID пользователя на стороне OAuth провайдера.
   * @return Пользователь с указанным ID на стороне OAuth провайдера.
   */
  public Optional<UserDTO> getByOAuthUserId(String oAuthUserId) {
    return this.userRepository.getByOAuthUserId(oAuthUserId).map(UserDTO::of);
  }

  // endregion
}
