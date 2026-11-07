package ru.lukesv.gradeup.learning.app.dtos.response;

import java.util.UUID;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.Nullable;
import ru.lukesv.gradeup.learning.app.dtos.service.TopicDTO;
import ru.lukesv.gradeup.learning.app.ids.WithTopicId;

/** Тело ответа для получения топика. */
@RequiredArgsConstructor(access = AccessLevel.PRIVATE)
@Getter
public final class GetTopicResponseDTO {
  // region Fields

  /** Топик. */
  private final Topic topic;

  // endregion
  // region Factories

  public static GetTopicResponseDTO of(TopicDTO topic) {
    return new GetTopicResponseDTO(Topic.of(topic));
  }

  // endregion
  // region Types

  /** Топик. */
  @RequiredArgsConstructor(access = AccessLevel.PRIVATE)
  @Getter
  public static class Topic implements WithTopicId {
    // region Fields

    /** ID. */
    private final UUID id;

    /** ID родительского топика. */
    private final @Nullable UUID parentId;

    /** Название топика. */
    private final String title;

    /** Содержимое топика. */
    private final String content;

    /** Версия данных. */
    private final long version;

    // endregion
    // region Public

    @Override
    public UUID getTopicId() {
      return this.id;
    }

    // endregion
    // region Factories

    public static Topic of(TopicDTO topic) {
      return new Topic(
          topic.getId(),
          topic.getParentId(),
          topic.getTitle(),
          topic.getContent(),
          topic.getVersion());
    }

    // endregion
  }

  // endregion
}
