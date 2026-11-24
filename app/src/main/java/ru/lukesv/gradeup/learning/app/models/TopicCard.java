package ru.lukesv.gradeup.learning.app.models;

import java.util.UUID;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import ru.lukesv.gradeup.learning.app.enums.TopicCardType;

/** Карточка топика. */
@RequiredArgsConstructor(access = AccessLevel.PRIVATE)
@Getter
public final class TopicCard {
  // region Fields

  /** ID. */
  private final UUID id;

  /** ID топика. */
  private final UUID topicId;

  /** ID блока в тексте топика. */
  private final String blockId;

  /** Тип карточки. */
  private final TopicCardType type;

  /** Вопрос. */
  private final String question;

  /** Ответ. */
  private final String answer;

  // endregion
  // region Factories

  public static TopicCard of(
      UUID id, UUID topicId, String blockId, TopicCardType type, String question, String answer) {
    return new TopicCard(id, topicId, blockId, type, question, answer);
  }

  // endregion
}
