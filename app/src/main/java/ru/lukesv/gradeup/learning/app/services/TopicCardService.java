package ru.lukesv.gradeup.learning.app.services;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.lukesv.gradeup.learning.app.ids.TopicId;
import ru.lukesv.gradeup.learning.app.models.TopicCard;
import ru.lukesv.gradeup.learning.app.repositories.postgres.TopicCardRepository;

/** Сервис для работы с карточками топиков. */
@Service
@RequiredArgsConstructor(access = AccessLevel.PACKAGE)
public class TopicCardService {
  // region Dependencies

  private final TopicCardParser topicCardParser;

  private final TopicCardRepository topicCardRepository;

  // endregion
  // region Public

  /**
   * Синхронизирует карточки топика с его содержимым.
   *
   * @param topicId ID топика.
   * @param content Содержимое топика.
   * @return Карточки топика после синхронизации.
   */
  @Transactional
  public List<TopicCard> sync(TopicId topicId, String content) {
    List<ParsedTopicCard> parsedCards = this.topicCardParser.parse(content);
    List<TopicCard> existingCards = this.topicCardRepository.getByTopicId(topicId);
    Set<String> parsedBlockIds = new HashSet<>();

    for (ParsedTopicCard parsedCard : parsedCards) {
      parsedBlockIds.add(parsedCard.getBlockId());
      this.topicCardRepository.upsert(
          topicId,
          parsedCard.getBlockId(),
          parsedCard.getType(),
          parsedCard.getQuestion(),
          parsedCard.getAnswer());
    }

    for (TopicCard existingCard : existingCards) {
      if (!parsedBlockIds.contains(existingCard.getBlockId())) {
        this.topicCardRepository.delete(topicId, existingCard.getBlockId());
      }
    }

    return this.topicCardRepository.getByTopicId(topicId);
  }

  // endregion
}
