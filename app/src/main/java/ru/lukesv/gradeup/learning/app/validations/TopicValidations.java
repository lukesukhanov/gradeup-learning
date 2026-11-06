package ru.lukesv.gradeup.learning.app.validations;

import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.Nullable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import ru.lukesv.gradeup.learning.app.codes.error.GradeupLearningServiceErrors;
import ru.lukesv.gradeup.learning.app.ids.TopicId;
import ru.lukesv.gradeup.learning.app.services.TopicService;
import ru.lukesv.shared.ids.UserId;
import ru.lukesv.shared.starters.service.exceptions.ServiceException;

/** Валидации, связанные с топиками. */
@Service
@RequiredArgsConstructor(access = AccessLevel.PACKAGE)
public class TopicValidations {
  // region Dependencies

  private final TopicService topicService;

  // endregion
  // region Public

  /**
   * Проверяет, что название топика уникально среди детей указанного родительского топика.
   *
   * @param userId ID пользователя.
   * @param parentTopicId ID родительского топика.
   * @param title Название топика.
   * @throws ServiceException В случае ошибки валидации.
   */
  public void requireUniqueTitle(UserId userId, @Nullable TopicId parentTopicId, String title) {
    boolean titleIsNotUnique = this.topicService.exists(userId, parentTopicId, title);

    if (titleIsNotUnique) {
      throw new ServiceException(
          HttpStatus.BAD_REQUEST, GradeupLearningServiceErrors.NOT_UNIQUE_TOPIC_TITLE);
    }
  }

  // endregion
}
