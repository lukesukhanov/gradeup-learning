package ru.lukesv.gradeup.learning.app.validators;

import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.Nullable;
import org.springframework.stereotype.Service;
import ru.lukesv.gradeup.learning.app.dtos.request.CreateTopicRequestDTO;
import ru.lukesv.gradeup.learning.app.ids.TopicId;
import ru.lukesv.gradeup.learning.app.validations.TopicValidations;
import ru.lukesv.shared.ids.UserId;
import ru.lukesv.shared.starters.service.exceptions.ServiceException;

/** Валидатор запроса на создание топика. */
@Service
@RequiredArgsConstructor(access = AccessLevel.PACKAGE)
public class CreateTopicRequestValidator {
  // region Dependencies

  private final TopicValidations topicValidations;

  // endregion
  // region Public

  /**
   * Валидирует запрос на создание топика.
   *
   * <ul>
   *   <li>Родительский топик существует.
   *   <li>Название топика уникально среди детей указанного родительского топика.
   * </ul>
   *
   * @param currentUserId ID текущего пользователя.
   * @param requestBody Тело запроса.
   * @return Результат валидации.
   * @throws ServiceException В случае ошибки валидации.
   */
  public Result validate(UserId currentUserId, CreateTopicRequestDTO requestBody) {
    String normalizedTitle = requestBody.getTitle().trim();
    TopicId parentId =
        requestBody.getParentId() == null ? null : TopicId.of(requestBody.getParentId());

    if (parentId != null) {
      this.topicValidations.requireExists(currentUserId, parentId);
    }

    this.topicValidations.requireUniqueTitle(currentUserId, parentId, normalizedTitle);
    return Result.of(parentId, normalizedTitle);
  }

  // endregion
  // region Types

  /** Результат валидации запроса на создание топика. */
  @RequiredArgsConstructor(access = AccessLevel.PRIVATE)
  @Builder(access = AccessLevel.PRIVATE)
  @Getter
  public static final class Result {
    // region Fields

    /** ID родительского топика. */
    private final @Nullable TopicId parentId;

    /** Нормализованное название топика. */
    private final String normalizedTitle;

    // endregion
    // region Factories

    private static Result of(@Nullable TopicId parentId, String normalizedTitle) {
      return Result.builder().parentId(parentId).normalizedTitle(normalizedTitle).build();
    }

    // endregion
  }

  // endregion
}
