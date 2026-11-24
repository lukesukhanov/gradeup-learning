package ru.lukesv.gradeup.learning.app.services;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import ru.lukesv.gradeup.learning.app.enums.TopicCardType;

/** Разобранная карточка топика. */
@RequiredArgsConstructor(access = AccessLevel.PRIVATE)
@Getter
public final class ParsedTopicCard {
  // region Fields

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

  public static ParsedTopicCard of(
      String blockId, TopicCardType type, String question, String answer) {
    return new ParsedTopicCard(blockId, type, question, answer);
  }

  // endregion
}
