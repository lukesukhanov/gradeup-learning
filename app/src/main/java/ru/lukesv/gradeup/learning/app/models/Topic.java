package ru.lukesv.gradeup.learning.app.models;

import java.util.UUID;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.Nullable;
import ru.lukesv.gradeup.learning.app.ids.WithTopicId;
import ru.lukesv.shared.ids.WithUserId;

/** Топик. */
@RequiredArgsConstructor(access = AccessLevel.PRIVATE)
@Getter
public class Topic implements WithTopicId, WithUserId {
  // region Fields

  /** ID. */
  private final UUID id;

  /** ID владельца. */
  private final UUID ownerId;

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

  @Override
  public UUID getUserId() {
    return this.ownerId;
  }

  // endregion
}
