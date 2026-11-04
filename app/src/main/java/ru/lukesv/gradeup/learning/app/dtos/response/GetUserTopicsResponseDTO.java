package ru.lukesv.gradeup.learning.app.dtos.response;

import java.util.List;
import java.util.UUID;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.Nullable;
import ru.lukesv.gradeup.learning.app.dtos.service.TopicDTO;
import ru.lukesv.gradeup.learning.app.ids.WithTopicId;
import ru.lukesv.gradeup.learning.app.models.Topic;

/** Тело ответа для получения топиков, принадлежащих указанному пользователю. */
@RequiredArgsConstructor
@Builder(access = AccessLevel.PRIVATE)
@Getter
public final class GetUserTopicsResponseDTO {
  // region Fields

  /** Топики, принадлежащие указанному пользователю. */
  private final List<Topic> topics;

  // endregion
  // region Factories

  public static GetUserTopicsResponseDTO of(List<TopicDTO> topics) {
    return GetUserTopicsResponseDTO.builder()
        .topics(topics.stream().map(Topic::of).toList())
        .build();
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

    /** ID родительского топика. */
    private final @Nullable UUID parentId;

    /** Название топика. */
    private final String title;

    /** Содержимое топика. */
    private final String content;

    /** Число карточек в топике. */
    private final int cardsCount;

    // endregion
    // region Public

    @Override
    public UUID getTopicId() {
      return this.id;
    }

    // endregion
    // region Factories

    public static Topic of(TopicDTO topic) {
      return Topic.builder()
          .id(topic.getId())
          .parentId(topic.getParentId())
          .title(topic.getTitle())
          .content(topic.getContent())
          .cardsCount(0)
          .build();
    }

    // endregion
  }

  // endregion
}
