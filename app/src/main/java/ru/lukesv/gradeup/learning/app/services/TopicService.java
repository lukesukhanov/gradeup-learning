package ru.lukesv.gradeup.learning.app.services;

import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.Nullable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.lukesv.gradeup.learning.app.dtos.service.ShortTopicDTO;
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

  private final TopicCardService topicCardService;

  // endregion
  // region Public

  /**
   * Есть ли у топика дочерний топик?
   *
   * @param topicId ID топика.
   * @return Есть ли у топика дочерний топик?
   */
  public boolean childTopicExists(TopicId topicId) {
    return this.topicRepository.childTopicExists(topicId);
  }

  /**
   * Создаёт топик.
   *
   * @param ownerId ID владельца.
   * @param parentId ID родительского топика.
   * @param title Название топика.
   * @return ID созданного топика.
   */
  public TopicId create(UserId ownerId, @Nullable TopicId parentId, String title) {
    return this.topicRepository.create(ownerId, parentId, title);
  }

  /**
   * Удаляет топик.
   *
   * @param ownerId ID владельца.
   * @param topicId ID топика.
   * @param version Версия данных.
   */
  public void delete(UserId ownerId, TopicId topicId, long version) {
    this.topicRepository.delete(ownerId, topicId, version);
  }

  /**
   * Существует ли топик?
   *
   * @param ownerId ID владельца.
   * @param topicId ID топика.
   * @return Существует ли топик?
   */
  public boolean exists(UserId ownerId, TopicId topicId) {
    return this.topicRepository.exists(ownerId, topicId);
  }

  /**
   * Существует ли топик?
   *
   * @param ownerId ID владельца.
   * @param parentId ID родительского топика.
   * @param title Название топика.
   * @return Существует ли топик?
   */
  public boolean exists(UserId ownerId, @Nullable TopicId parentId, String title) {
    return this.topicRepository.exists(ownerId, parentId, title);
  }

  /**
   * Возвращает топики, принадлежащие указанному пользователю.
   *
   * @param ownerId ID владельца.
   * @return Топики, принадлежащие указанному пользователю.
   */
  public List<ShortTopicDTO> get(UserId ownerId) {
    return this.topicRepository.get(ownerId).stream().map(ShortTopicDTO::of).toList();
  }

  /**
   * Возвращает топик по ID.
   *
   * @param ownerId ID владельца.
   * @param topicId ID топика.
   * @return Топик.
   */
  public Optional<TopicDTO> get(UserId ownerId, TopicId topicId) {
    return this.topicRepository.get(ownerId, topicId).map(TopicDTO::of);
  }

  /**
   * Обновляет топик.
   *
   * @param topic Топик.
   * @param updatedTitle Обновлённое название топика.
   * @param updatedContent Обновлённое содержимое топика.
   * @param parsedCards Разобранные карточки обновлённого содержимого.
   * @param version Версия данных.
   * @return Был ли топик обновлён?
   */
  @Transactional
  public boolean patch(
      TopicDTO topic,
      @Nullable String updatedTitle,
      @Nullable String updatedContent,
      List<ParsedTopicCard> parsedCards,
      long version) {
    TopicId topicId = TopicId.of(topic);
    Map<String, Object> fieldsToUpdate = new HashMap<>();

    if (updatedTitle != null && !updatedTitle.equals(topic.getTitle())) {
      fieldsToUpdate.put("title", updatedTitle);
    }

    if (updatedContent != null && !updatedContent.equals(topic.getContent())) {
      fieldsToUpdate.put("content", updatedContent);
    }

    fieldsToUpdate = Collections.unmodifiableMap(fieldsToUpdate);

    if (fieldsToUpdate.isEmpty()) {
      return false;
    }

    boolean contentChanged = fieldsToUpdate.containsKey("content");
    this.topicRepository.patch(topicId, fieldsToUpdate, version);

    if (contentChanged && updatedContent != null) {
      this.topicCardService.sync(topicId, parsedCards);
    }

    return true;
  }

  // endregion
}
