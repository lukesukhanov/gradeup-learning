package ru.lukesv.gradeup.learning.app.dtos.response;

import java.util.UUID;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import ru.lukesv.gradeup.learning.app.ids.TopicId;
import ru.lukesv.gradeup.learning.app.ids.WithTopicId;

/** Тело ответа для создания топика. */
@RequiredArgsConstructor(access = AccessLevel.PRIVATE)
@Builder(access = AccessLevel.PRIVATE)
@Getter
public final class CreateTopicResponseDTO {
  // region Fields

  /** Созданный топик. */
  private final Topic topic;

  // endregion
  // region Factories

  public static CreateTopicResponseDTO of(TopicId topicId) {
    return CreateTopicResponseDTO.builder().topic(Topic.of(topicId)).build();
  }

  // endregion
  // region Types

  /** Топик. */
  @RequiredArgsConstructor(access = AccessLevel.PRIVATE)
  @Builder(access = AccessLevel.PRIVATE)
  @Getter
  public static class Topic implements WithTopicId {
    // region Fields

    /** ID. */
    private final UUID id;

    // endregion
    // region Public

    @Override
    public UUID getTopicId() {
      return this.id;
    }

    // endregion
    // region Factories

    public static Topic of(TopicId topicId) {
      return Topic.builder().id(topicId.getValue()).build();
    }

    // endregion
  }

  // endregion
}
