package ru.lukesv.gradeup.learning.app.dtos.request;

import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

/** Тело запроса для удаления топика. */
@RequiredArgsConstructor
@Getter
public final class DeleteTopicRequestDTO {
  // region Fields

  /** Версия данных. */
  @NotNull private final Long version;

  // endregion
}
