package ru.lukesv.gradeup.learning.app.dtos.service;

import java.util.UUID;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import ru.lukesv.gradeup.learning.app.models.TopicCardWithTopicTitle;

/** Карточка для повторения. */
@RequiredArgsConstructor(access = AccessLevel.PRIVATE)
@Getter
public final class RepetitionCardDTO {
  // region Fields

  /** ID. */
  private final UUID id;

  /** ID топика. */
  private final UUID topicId;

  /** Название топика. */
  private final String topicTitle;

  /** Вопрос. */
  private final String question;

  /** Ответ. */
  private final String answer;

  // endregion
  // region Factories

  public static RepetitionCardDTO of(TopicCardWithTopicTitle card) {
    return new RepetitionCardDTO(
        card.getId(),
        card.getTopicId(),
        card.getTopicTitle(),
        card.getQuestion(),
        card.getAnswer());
  }

  // endregion
}
