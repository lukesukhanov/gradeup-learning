package ru.lukesv.gradeup.learning.app.dtos.request;

import jakarta.validation.constraints.NotBlank;
import java.util.UUID;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.Nullable;

/** Тело запроса для создания топика. */
@RequiredArgsConstructor(access = AccessLevel.PRIVATE)
@Getter
public final class CreateTopicRequestDTO {
  // region Fields

  /** ID родительского топика. */
  private final @Nullable UUID parentId;

  /** Название топика. */
  @NotBlank private final String title;

  // endregion
}
