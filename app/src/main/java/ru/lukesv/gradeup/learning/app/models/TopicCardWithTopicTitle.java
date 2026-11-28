package ru.lukesv.gradeup.learning.app.models;

import java.util.UUID;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

/** Карточка топика. */
@RequiredArgsConstructor(access = AccessLevel.PRIVATE)
@Getter
public final class TopicCardWithTopicTitle {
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

  public static TopicCardWithTopicTitle of(
      UUID id, UUID topicId, String topicTitle, String question, String answer) {
    return new TopicCardWithTopicTitle(id, topicId, topicTitle, question, answer);
  }

  // endregion
}
