package ru.lukesv.gradeup.learning.app.services;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.Nullable;
import org.springframework.stereotype.Service;
import ru.lukesv.gradeup.learning.app.dtos.service.RepetitionCardDTO;
import ru.lukesv.gradeup.learning.app.ids.TopicId;
import ru.lukesv.shared.ids.UserId;

/** Менеджер для работы с повторением карточек топиков. */
@Service
@RequiredArgsConstructor(access = AccessLevel.PACKAGE)
public class TopicCardRepetitionManager {
  // region Dependencies

  private final TopicCardService topicCardService;

  // endregion
  // region Public

  /**
   * Возвращает карточки топиков в случайном порядке для повторения.
   *
   * @param ownerId ID владельца.
   * @param topicIds ID топиков или {@code null}, если нужны карточки всех топиков.
   * @return Карточки топиков в случайном порядке для повторения.
   */
  public List<RepetitionCardDTO> getShuffledTopicCards(
      UserId ownerId, @Nullable List<TopicId> topicIds) {
    List<RepetitionCardDTO> cards =
        new ArrayList<>(
            this.topicCardService.get(ownerId, topicIds).stream()
                .map(RepetitionCardDTO::of)
                .toList());
    Collections.shuffle(cards);
    return Collections.unmodifiableList(cards);
  }

  // endregion
}
