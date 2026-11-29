package ru.lukesv.gradeup.learning.app.validators;

import java.text.Normalizer;
import java.util.List;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.Nullable;
import org.springframework.stereotype.Service;
import ru.lukesv.gradeup.learning.app.dtos.request.PatchTopicRequestDTO;
import ru.lukesv.gradeup.learning.app.dtos.service.TopicDTO;
import ru.lukesv.gradeup.learning.app.ids.TopicId;
import ru.lukesv.gradeup.learning.app.services.ParsedTopicCard;
import ru.lukesv.gradeup.learning.app.validations.TopicValidations;
import ru.lukesv.shared.ids.UserId;
import ru.lukesv.shared.starters.service.exceptions.ServiceException;
import ru.lukesv.shared.starters.service.validations.ServiceValidations;

/** Валидатор запроса на обновление топика. */
@Service
@RequiredArgsConstructor(access = AccessLevel.PACKAGE)
public class PatchTopicRequestValidator {
  // region Dependencies

  private final ServiceValidations serviceValidations;

  private final TopicValidations topicValidations;

  // endregion
  // region Public

  /**
   * Валидирует запрос на обновление топика.
   *
   * <ul>
   *   <li>Топик существует.
   *   <li>Переданная версия данных не устарела.
   *   <li>Название топика не задано или задано корректно.
   *   <li>Содержимое топика не задано или размечено корректно.
   * </ul>
   *
   * @param currentUserId ID текущего пользователя.
   * @param topicId ID топика.
   * @param requestBody Тело запроса.
   * @return Результат валидации.
   * @throws ServiceException В случае ошибки валидации.
   */
  public Result validate(UserId currentUserId, TopicId topicId, PatchTopicRequestDTO requestBody) {
    TopicDTO topic = this.topicValidations.requireExistsAndGet(currentUserId, topicId);
    this.serviceValidations.requireNotOutdatedVersion(topic.getVersion(), requestBody.getVersion());
    String normalizedTitle =
        requestBody.getTitle() == null
            ? null
            : this.requireCorrectTitle(currentUserId, topic, requestBody.getTitle());
    List<ParsedTopicCard> parsedCards =
        requestBody.getContent() == null
            ? List.of()
            : this.topicValidations.requireValidContentAndGetCards(requestBody.getContent());
    return Result.of(topic, normalizedTitle, parsedCards);
  }

  // endregion
  // region Private

  /**
   * Проверяет корректность переданного названия топика.
   *
   * <ul>
   *   <li>Название топика не является строкой из одних пробельных символов.
   *   <li>Название топика уникально среди детей указанного родительского топика.
   * </ul>
   *
   * @param currentUserId ID текущего пользователя.
   * @param topic Топик.
   * @param title Название топика.
   * @return Нормализованное название топика.
   * @throws ServiceException В случае ошибки валидации.
   */
  private String requireCorrectTitle(UserId currentUserId, TopicDTO topic, String title) {
    this.serviceValidations.requireNotBlankRequestParam("title", title);
    String normalizedTitle = Normalizer.normalize(title.trim(), Normalizer.Form.NFC);

    if (!normalizedTitle.equals(topic.getTitle())) {
      TopicId parentTopicId = topic.getParentId() == null ? null : TopicId.of(topic.getParentId());
      this.topicValidations.requireUniqueTitle(currentUserId, parentTopicId, normalizedTitle);
    }

    return normalizedTitle;
  }

  // endregion
  // region Types

  /** Результат валидации запроса на обновление топика. */
  @RequiredArgsConstructor(access = AccessLevel.PRIVATE)
  @Getter
  public static final class Result {
    // region Fields

    /** Топик. */
    private final TopicDTO topic;

    /** Нормализованное обновлённое название топика. */
    private final @Nullable String normalizedUpdatedTitle;

    /** Разобранные карточки обновлённого содержимого. */
    private final List<ParsedTopicCard> parsedCards;

    // endregion
    // region Factories

    private static Result of(
        TopicDTO topic, @Nullable String updatedTitle, List<ParsedTopicCard> parsedCards) {
      return new Result(topic, updatedTitle, parsedCards);
    }

    // endregion
  }

  // endregion
}
