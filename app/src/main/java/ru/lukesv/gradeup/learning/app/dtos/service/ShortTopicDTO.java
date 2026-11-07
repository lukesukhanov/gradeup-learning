package ru.lukesv.gradeup.learning.app.dtos.service;

import java.util.UUID;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.Nullable;
import ru.lukesv.gradeup.learning.app.ids.WithTopicId;
import ru.lukesv.gradeup.learning.app.models.ShortTopic;

/** Топик. */
@RequiredArgsConstructor(access = AccessLevel.PROTECTED)
@Getter
public class ShortTopicDTO implements WithTopicId {
  // region Fields

  /** ID. */
  private final UUID id;

  /** ID родительского топика. */
  private final @Nullable UUID parentId;

  /** Название топика. */
  private final String title;

  // endregion
  // region Public

  @Override
  public UUID getTopicId() {
    return this.id;
  }

  // endregion
  // region Factories

  public static ShortTopicDTO of(ShortTopic topic) {
    return new ShortTopicDTO(topic.getId(), topic.getParentId(), topic.getTitle());
  }

  // endregion
}
