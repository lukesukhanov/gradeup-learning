package ru.lukesv.gradeup.learning.app.ids;

import java.util.UUID;

/** Модель с ID топика. */
public interface WithTopicId {
  // region Public

  /**
   * Возвращает ID топика.
   *
   * @return ID топика.
   */
  UUID getTopicId();

  // endregion
}
