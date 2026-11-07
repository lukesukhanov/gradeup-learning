package ru.lukesv.gradeup.learning.app.validators;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import ru.lukesv.gradeup.learning.app.dtos.service.TopicDTO;
import ru.lukesv.gradeup.learning.app.ids.TopicId;
import ru.lukesv.gradeup.learning.app.validations.TopicValidations;
import ru.lukesv.shared.ids.UserId;
import ru.lukesv.shared.starters.service.exceptions.ServiceException;

/** Валидатор запроса на получение топика. */
@Service
@RequiredArgsConstructor(access = AccessLevel.PACKAGE)
public class GetTopicRequestValidator {
  // region Dependencies

  private final TopicValidations topicValidations;

  // endregion
  // region Public

  /**
   * Валидирует запрос на получение топика.
   *
   * <ul>
   *   <li>Топик существует.
   * </ul>
   *
   * @param currentUserId ID текущего пользователя.
   * @param topicId ID топика.
   * @return Результат валидации.
   * @throws ServiceException В случае ошибки валидации.
   */
  public Result validate(UserId currentUserId, TopicId topicId) {
    TopicDTO topic = this.topicValidations.requireExistsAndGet(currentUserId, topicId);
    return Result.of(topic);
  }

  // endregion
  // region Types

  /** Результат валидации запроса на получение топика. */
  @RequiredArgsConstructor(access = AccessLevel.PRIVATE)
  @Getter
  public static final class Result {
    // region Fields

    /** Топик. */
    private final TopicDTO topic;

    // endregion
    // region Factories

    private static Result of(TopicDTO topic) {
      return new Result(topic);
    }

    // endregion
  }

  // endregion
}
