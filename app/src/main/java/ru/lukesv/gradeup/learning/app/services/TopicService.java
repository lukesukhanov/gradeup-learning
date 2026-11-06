package ru.lukesv.gradeup.learning.app.services;

import java.util.List;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.Nullable;
import org.springframework.stereotype.Service;
import ru.lukesv.gradeup.learning.app.dtos.service.TopicDTO;
import ru.lukesv.gradeup.learning.app.ids.TopicId;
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
   * Существует ли топик?
   *
   * @param ownerId ID владельца.
   * @param parentTopicId ID родительского топика.
   * @param title Название топика.
   * @return Существует ли топик?
   */
  public boolean exists(UserId ownerId, @Nullable TopicId parentTopicId, String title) {
    return this.topicRepository.exists(ownerId, parentTopicId, title);
  }

  /**
   * Возвращает топики, принадлежащие указанному пользователю.
   *
   * @param ownerId ID владельца.
   * @return Топики, принадлежащие указанному пользователю.
   */
  public List<TopicDTO> getByOwnerId(UserId ownerId) {
    return this.topicRepository.getByOwnerId(ownerId).stream().map(TopicDTO::of).toList();
  }

  // endregion
}
