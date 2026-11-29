package ru.lukesv.gradeup.learning.app.dtos.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.util.UUID;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.Nullable;
import ru.lukesv.gradeup.learning.app.constants.TopicLimits;

/** Тело запроса для создания топика. */
@RequiredArgsConstructor
@Getter
public final class CreateTopicRequestDTO {
  // region Fields

  /** ID родительского топика. */
  private final @Nullable UUID parentId;

  /** Название топика. */
  @NotBlank
  @Size(max = TopicLimits.TITLE_MAX_LENGTH)
  private final String title;

  // endregion
}
