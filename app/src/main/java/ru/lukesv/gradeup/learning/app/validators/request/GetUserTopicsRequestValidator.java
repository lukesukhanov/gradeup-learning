package ru.lukesv.gradeup.learning.app.validators.request;

import java.util.UUID;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import ru.lukesv.gradeup.learning.app.validations.UserValidations;
import ru.lukesv.shared.ids.UserId;
import ru.lukesv.shared.starters.service.exceptions.ServiceException;

/** Валидатор запроса на получение топиков, принадлежащих указанному пользователю. */
@Service
@RequiredArgsConstructor(access = AccessLevel.PACKAGE)
public class GetUserTopicsRequestValidator {
  // region Dependencies

  private final UserValidations userValidations;

  // endregion
  // region Public

  /**
   * Валидирует запрос на получение топиков, принадлежащих указанному пользователю.
   *
   * <ul>
   *   <li>Пользователь с указанным ID принадлежит пользователю с указанным ID на стороне OAuth
   *       провайдера.
   * </ul>
   *
   * @param oAuthUserId ID пользователя на стороне OAuth провайдера.
   * @param userId ID пользователя из переменной пути.
   * @return Результат валидации.
   * @throws ServiceException В случае ошибки валидации.
   */
  public Result validate(String oAuthUserId, UUID userId) {
    this.userValidations.requireUserBelongsToOAuthUser(oAuthUserId, userId);
    return Result.of(UserId.of(userId));
  }

  // endregion
  // region Types

  /**
   * Результат валидации запроса на создание нового процесса OIDC или обновление существующей сессии
   * пользователя.
   */
  @RequiredArgsConstructor(access = AccessLevel.PRIVATE)
  @Builder(access = AccessLevel.PRIVATE)
  @Getter
  public static final class Result {
    // region Fields

    /** ID пользователя, чьи топики нужно получить. */
    private final UserId userId;

    // endregion
    // region Factories

    private static Result of(UserId userId) {
      return Result.builder().userId(userId).build();
    }

    // endregion
  }

  // endregion
}
