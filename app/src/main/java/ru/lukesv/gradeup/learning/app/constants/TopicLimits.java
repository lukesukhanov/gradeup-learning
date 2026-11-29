package ru.lukesv.gradeup.learning.app.constants;

/** Ограничения на размеры полей топика. */
public interface TopicLimits {
  // region Constants

  /** Максимальная длина содержимого топика. */
  int CONTENT_MAX_LENGTH = 100_000;

  /** Максимальная длина названия топика. */
  int TITLE_MAX_LENGTH = 255;

  // endregion
}
