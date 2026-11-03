package ru.lukesv.gradeup.learning.app.validations;

import java.util.UUID;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import ru.lukesv.gradeup.learning.app.dtos.service.UserDTO;
import ru.lukesv.gradeup.learning.app.services.UserService;
import ru.lukesv.shared.starters.service.codes.ServiceErrors;
import ru.lukesv.shared.starters.service.exceptions.ServiceException;

/** Валидации пользователя. */
@Service
@RequiredArgsConstructor(access = AccessLevel.PACKAGE)
public class UserValidations {
  // region Dependencies

  private final UserService userService;

  // endregion
  // region Public

  /**
   * Проверяет, что пользователь с указанным ID принадлежит пользователю с указанным ID на стороне
   * OAuth провайдера.
   *
   * @param oAuthUserId ID пользователя на стороне OAuth провайдера.
   * @param userId ID пользователя.
   * @throws ServiceException В случае ошибки валидации.
   */
  public void requireUserBelongsToOAuthUser(String oAuthUserId, UUID userId) {
    UserDTO user = this.userService.getOrCreateByOAuthUserId(oAuthUserId);

    if (!user.getId().equals(userId)) {
      throw new ServiceException(
          HttpStatus.FORBIDDEN, ServiceErrors.USER_DOESNT_BELONG_TO_OAUTH_USER);
    }
  }

  // endregion
}
