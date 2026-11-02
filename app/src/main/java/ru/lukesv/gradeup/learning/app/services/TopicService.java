package ru.lukesv.gradeup.learning.app.services;

import java.util.List;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import ru.lukesv.gradeup.learning.app.models.Topic;
import ru.lukesv.gradeup.learning.app.repositories.postgres.TopicRepository;
import ru.lukesv.shared.ids.UserId;

/** Сервис для работы с топиками. */
@Service
@RequiredArgsConstructor(access = AccessLevel.PACKAGE)
public class TopicService {
  // region Dependencies

  private final TopicRepository topicRepository;

  // endregion
  // region Public

  /**
   * Возвращает топики, принадлежащие указанному пользователю.
   *
   * @param ownerId ID владельца.
   * @return Топики, принадлежащие указанному пользователю.
   */
  public List<Topic> getByOwnerId(UserId ownerId) {
    return this.topicRepository.getByOwnerId(ownerId);
  }

  // endregion
}
