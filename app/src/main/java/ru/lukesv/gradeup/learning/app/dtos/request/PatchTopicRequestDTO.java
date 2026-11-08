package ru.lukesv.gradeup.learning.app.dtos.request;

import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.Nullable;

/** Тело запроса для обновления топика. */
@RequiredArgsConstructor
@Getter
public final class PatchTopicRequestDTO {
  // region Fields

  /** Название топика. */
  private final @Nullable String title;

  /** Содержимое топика. */
  private final @Nullable String content;

  /** Версия данных. */
  @NotNull private final Long version;

  // endregion
}
