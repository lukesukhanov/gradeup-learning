package ru.lukesv.gradeup.learning.app.models;

import java.util.UUID;
import lombok.Getter;
import org.jspecify.annotations.Nullable;

/** Топик. */
@Getter
public class Topic extends ShortTopic {
  // region Fields

  /** Содержимое топика. */
  private final String content;

  /** Версия данных. */
  private final long version;

  // endregion
  // region Constructors

  @SuppressWarnings("UnusedMethod")
  private Topic(UUID id, @Nullable UUID parentId, String title, String content, long version) {
    super(id, parentId, title);
    this.content = content;
    this.version = version;
  }

  // endregion
}
