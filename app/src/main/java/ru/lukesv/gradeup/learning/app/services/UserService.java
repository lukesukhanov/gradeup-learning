package ru.lukesv.gradeup.learning.app.services;

import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import ru.lukesv.gradeup.learning.app.repositories.postgres.UserRepository;
import ru.lukesv.shared.ids.UserId;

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
   * @return ID существующего или созданного пользователя.
   */
  public UserId getOrCreateByOAuthUserId(String oAuthUserId) {
    return this.userRepository
        .getByOAuthUserId(oAuthUserId)
        .orElseGet(() -> this.userRepository.create(oAuthUserId));
  }

  // endregion
}
