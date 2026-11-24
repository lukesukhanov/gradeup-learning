package ru.lukesv.gradeup.learning.app.validations;

import java.util.List;
import java.util.Map;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.Nullable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import ru.lukesv.gradeup.learning.app.codes.error.GradeupLearningServiceErrors;
import ru.lukesv.gradeup.learning.app.constants.GradeupLearningServiceErrorDataKeys;
import ru.lukesv.gradeup.learning.app.dtos.service.TopicDTO;
import ru.lukesv.gradeup.learning.app.ids.TopicId;
import ru.lukesv.gradeup.learning.app.services.ParsedTopicCard;
import ru.lukesv.gradeup.learning.app.services.TopicCardParser;
import ru.lukesv.gradeup.learning.app.services.TopicService;
import ru.lukesv.shared.ids.UserId;
import ru.lukesv.shared.starters.service.exceptions.ServiceException;

/** Валидации, связанные с топиками. */
@Service
@RequiredArgsConstructor(access = AccessLevel.PACKAGE)
public class TopicValidations {
  // region Dependencies

  private final TopicService topicService;

  private final TopicCardParser topicCardParser;

  // endregion
  // region Public

  /**
   * Проверяет, что топик существует.
   *
   * @param ownerId ID владельца.
   * @param topicId ID топика.
   * @throws ServiceException В случае ошибки валидации.
   */
  public void requireExists(UserId ownerId, TopicId topicId) {
    boolean topicExists = this.topicService.exists(ownerId, topicId);

    if (!topicExists) {
      throw new ServiceException(
          HttpStatus.NOT_FOUND,
          GradeupLearningServiceErrors.TOPIC_NOT_FOUND,
          Map.of(GradeupLearningServiceErrorDataKeys.TOPIC_ID, topicId));
    }
  }

  /**
   * Проверяет, что топик существует и возвращает его.
   *
   * @param ownerId ID владельца.
   * @param topicId ID топика.
   * @throws ServiceException В случае ошибки валидации.
   */
  public TopicDTO requireExistsAndGet(UserId ownerId, TopicId topicId) {
    return this.topicService
        .get(ownerId, topicId)
        .orElseThrow(
            () ->
                new ServiceException(
                    HttpStatus.NOT_FOUND,
                    GradeupLearningServiceErrors.TOPIC_NOT_FOUND,
                    Map.of(GradeupLearningServiceErrorDataKeys.TOPIC_ID, topicId)));
  }

  /**
   * Проверяет, что у топика нет дочернего топика.
   *
   * @param topicId ID топика.
   * @throws ServiceException В случае ошибки валидации.
   */
  public void requireNoChildTopic(TopicId topicId) {
    boolean childTopicExists = this.topicService.childTopicExists(topicId);

    if (childTopicExists) {
      throw new ServiceException(
          HttpStatus.CONFLICT, GradeupLearningServiceErrors.CHILD_TOPIC_EXISTS);
    }
  }

  /**
   * Проверяет корректность содержимого топика и возвращает разобранные карточки.
   *
   * <ul>
   *   <li>У каждой карточки задан маркер блока.
   *   <li>Маркеры имеют формат {@code [0-9a-z]{8}}.
   *   <li>Маркеры уникальны в пределах содержимого.
   * </ul>
   *
   * @param content Содержимое топика.
   * @return Разобранные карточки топика.
   * @throws ServiceException В случае ошибки валидации.
   */
  public List<ParsedTopicCard> requireValidContentAndGetCards(String content) {
    return this.topicCardParser.parse(content);
  }

  /**
   * Проверяет, что название топика уникально среди детей указанного родительского топика.
   *
   * @param ownerId ID владельца.
   * @param parentTopicId ID родительского топика.
   * @param title Название топика.
   * @throws ServiceException В случае ошибки валидации.
   */
  public void requireUniqueTitle(UserId ownerId, @Nullable TopicId parentTopicId, String title) {
    boolean titleIsNotUnique = this.topicService.exists(ownerId, parentTopicId, title);

    if (titleIsNotUnique) {
      throw new ServiceException(
          HttpStatus.BAD_REQUEST, GradeupLearningServiceErrors.NOT_UNIQUE_TOPIC_TITLE);
    }
  }

  // endregion
}
