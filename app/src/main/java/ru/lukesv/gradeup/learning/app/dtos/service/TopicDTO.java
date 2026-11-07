package ru.lukesv.gradeup.learning.app.dtos.service;

import java.util.UUID;
import lombok.Getter;
import org.jspecify.annotations.Nullable;
import ru.lukesv.gradeup.learning.app.models.Topic;

/** Топик. */
@Getter
public class TopicDTO extends ShortTopicDTO {
  // region Fields

  /** Содержимое топика. */
  private final String content;

  /** Версия данных. */
  private final long version;

  // endregion
  // region Constructors

  private TopicDTO(UUID id, @Nullable UUID parentId, String title, String content, long version) {
    super(id, parentId, title);
    this.content = content;
    this.version = version;
  }

  // endregion
  // region Factories

  public static TopicDTO of(Topic topic) {
    return new TopicDTO(
        topic.getId(),
        topic.getParentId(),
        topic.getTitle(),
        topic.getContent(),
        topic.getVersion());
  }

  // endregion
}
