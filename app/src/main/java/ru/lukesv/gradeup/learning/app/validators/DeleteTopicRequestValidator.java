package ru.lukesv.gradeup.learning.app.validators;

import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import ru.lukesv.gradeup.learning.app.dtos.request.DeleteTopicRequestDTO;
import ru.lukesv.gradeup.learning.app.dtos.service.TopicDTO;
import ru.lukesv.gradeup.learning.app.ids.TopicId;
import ru.lukesv.gradeup.learning.app.validations.TopicValidations;
import ru.lukesv.shared.ids.UserId;
import ru.lukesv.shared.starters.service.exceptions.ServiceException;
import ru.lukesv.shared.starters.service.validations.ServiceValidations;

/** Валидатор запроса на удаление топика. */
@Service
@RequiredArgsConstructor(access = AccessLevel.PACKAGE)
public class DeleteTopicRequestValidator {
  // region Dependencies

  private final ServiceValidations serviceValidations;

  private final TopicValidations topicValidations;

  // endregion
  // region Public

  /**
   * Валидирует запрос на удаление топика.
   *
   * <ul>
   *   <li>Топик существует.
   *   <li>Переданная версия данных не устарела.
   *   <li>У топика нет дочернего топика.
   * </ul>
   *
   * @param currentUserId ID текущего пользователя.
   * @param topicId ID топика, который надо удалить.
   * @param requestBody Тело запроса.
   * @throws ServiceException В случае ошибки валидации.
   */
  public void validate(UserId currentUserId, TopicId topicId, DeleteTopicRequestDTO requestBody) {
    TopicDTO topic = this.topicValidations.requireExistsAndGet(currentUserId, topicId);
    this.serviceValidations.requireNotOutdatedVersion(topic.getVersion(), requestBody.getVersion());
    this.topicValidations.requireNoChildTopic(topicId);
  }

  // endregion
}
