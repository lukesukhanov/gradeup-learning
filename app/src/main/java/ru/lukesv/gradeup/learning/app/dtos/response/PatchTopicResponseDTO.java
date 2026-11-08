package ru.lukesv.gradeup.learning.app.dtos.response;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

/** Тело ответа для обновления топика. */
@RequiredArgsConstructor(access = AccessLevel.PRIVATE)
@Getter
public final class PatchTopicResponseDTO {
  // region Fields

  /** Топик. */
  private final Topic topic;

  // endregion
  // region Factories

  public static PatchTopicResponseDTO of(long version) {
    return new PatchTopicResponseDTO(Topic.of(version));
  }

  // endregion
  // region Types

  /** Топик. */
  @RequiredArgsConstructor(access = AccessLevel.PRIVATE)
  @Getter
  public static class Topic {
    // region Fields

    /** Версия данных. */
    private final long version;

    // endregion
    // region Factories

    public static Topic of(long version) {
      return new Topic(version);
    }

    // endregion
  }

  // endregion
}
