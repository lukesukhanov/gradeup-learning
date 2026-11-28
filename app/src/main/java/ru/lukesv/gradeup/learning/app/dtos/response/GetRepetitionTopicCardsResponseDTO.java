package ru.lukesv.gradeup.learning.app.dtos.response;

import java.util.List;
import java.util.UUID;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import ru.lukesv.gradeup.learning.app.dtos.service.RepetitionCardDTO;

/** Тело ответа для получения карточек в случайном порядке для повторения. */
@RequiredArgsConstructor(access = AccessLevel.PRIVATE)
@Getter
public final class GetRepetitionTopicCardsResponseDTO {
  // region Fields

  /** Карточки в случайном порядке для повторения. */
  private final List<Card> cards;

  // endregion
  // region Factories

  public static GetRepetitionTopicCardsResponseDTO of(List<RepetitionCardDTO> cards) {
    return new GetRepetitionTopicCardsResponseDTO(cards.stream().map(Card::of).toList());
  }

  // endregion
  // region Types

  /** Карточка для повторения. */
  @RequiredArgsConstructor(access = AccessLevel.PRIVATE)
  @Getter
  public static final class Card {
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

    public static Card of(RepetitionCardDTO card) {
      return new Card(
          card.getId(),
          card.getTopicId(),
          card.getTopicTitle(),
          card.getQuestion(),
          card.getAnswer());
    }

    // endregion
  }

  // endregion
}
