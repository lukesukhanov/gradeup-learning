package ru.lukesv.gradeup.learning.app.dtos.request;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.Nullable;
import ru.lukesv.gradeup.learning.app.constants.TopicLimits;

/** Тело запроса для обновления топика. */
@RequiredArgsConstructor
@Getter
public final class PatchTopicRequestDTO {
  // region Fields

  /** Название топика. */
  @Size(max = TopicLimits.TITLE_MAX_LENGTH)
  private final @Nullable String title;

  /** Содержимое топика. */
  @Size(max = TopicLimits.CONTENT_MAX_LENGTH)
  private final @Nullable String content;

  /** Версия данных. */
  @NotNull private final Long version;

  // endregion
}
