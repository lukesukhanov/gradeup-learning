package ru.lukesv.gradeup.learning.app.dtos.service;

import java.util.UUID;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.Nullable;
import ru.lukesv.gradeup.learning.app.ids.WithTopicId;
import ru.lukesv.gradeup.learning.app.models.Topic;

/** Топик. */
@RequiredArgsConstructor(access = AccessLevel.PRIVATE)
@Builder(access = AccessLevel.PRIVATE)
@Getter
public class TopicDTO implements WithTopicId {
  // region Fields

  /** ID. */
  private final UUID id;

  /** ID родительского топика. */
  private final @Nullable UUID parentId;

  /** Название топика. */
  private final String title;

  /** Содержимое топика. */
  private final String content;

  // endregion
  // region Public

  @Override
  public UUID getTopicId() {
    return this.id;
  }

  // endregion
  // region Factories

  public static TopicDTO of(Topic topic) {
    return TopicDTO.builder()
        .id(topic.getId())
        .parentId(topic.getParentId())
        .title(topic.getTitle())
        .content(topic.getContent())
        .build();
  }

  // endregion
}
