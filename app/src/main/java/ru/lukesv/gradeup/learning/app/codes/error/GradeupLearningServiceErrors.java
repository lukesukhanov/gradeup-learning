package ru.lukesv.gradeup.learning.app.codes.error;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import ru.lukesv.shared.starters.service.codes.ServiceError;

/** Сервисные ошибки сервиса gradeup-learning. */
@RequiredArgsConstructor(access = AccessLevel.PRIVATE)
@Getter
public enum GradeupLearningServiceErrors implements ServiceError {
  // region Enum constants
  // region 003.0000 Topic

  /** Топик с указанным названием уже существует. */
  NOT_UNIQUE_TOPIC_TITLE("003.0001", "topic.notUniqueTitle"),

  /** Топик не найден. */
  TOPIC_NOT_FOUND("003.0002", "topic.notFound"),

  /** У топика есть дочерний топик. */
  CHILD_TOPIC_EXISTS("003.0003", "topic.childTopicExists"),

  /** У блока-карточки отсутствует ID. */
  TOPIC_CARD_BLOCK_ID_MISSING("003.0004", "topicCard.blockIdMissing"),

  /** Некорректный ID блока-карточки. */
  TOPIC_CARD_BLOCK_ID_INVALID("003.0005", "topicCard.blockIdInvalid"),

  /** ID блока-карточки повторяется в топике. */
  TOPIC_CARD_BLOCK_ID_DUPLICATE("003.0006", "topicCard.blockIdDuplicate");

  // endregion
  // endregion
  // region Fields

  /** Код ошибки. */
  private final String code;

  /** Ключ для текста ошибки. */
  private final String messageKey;

  // endregion
}
