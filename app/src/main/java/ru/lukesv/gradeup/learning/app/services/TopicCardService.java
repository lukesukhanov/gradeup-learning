package ru.lukesv.gradeup.learning.app.services;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.Nullable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.lukesv.gradeup.learning.app.ids.TopicId;
import ru.lukesv.gradeup.learning.app.models.TopicCard;
import ru.lukesv.gradeup.learning.app.models.TopicCardWithTopicTitle;
import ru.lukesv.gradeup.learning.app.repositories.postgres.TopicCardRepository;
import ru.lukesv.shared.ids.UserId;

/** Сервис для работы с карточками топиков. */
@Service
@RequiredArgsConstructor(access = AccessLevel.PACKAGE)
public class TopicCardService {
  // region Dependencies

  private final TopicCardRepository topicCardRepository;

  // endregion
  // region Public

  /**
   * Возвращает карточки владельца по указанным топикам.
   *
   * @param ownerId ID владельца.
   * @param topicIds ID топиков или {@code null}, если нужны карточки всех топиков.
   * @return Карточки владельца.
   */
  public List<TopicCardWithTopicTitle> get(UserId ownerId, @Nullable List<TopicId> topicIds) {
    return this.topicCardRepository.get(ownerId, topicIds);
  }

  /**
   * Синхронизирует карточки топика с его содержимым.
   *
   * @param topicId ID топика.
   * @param parsedCards Разобранные карточки топика.
   */
  @Transactional
  public void sync(TopicId topicId, List<ParsedTopicCard> parsedCards) {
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
  }

  // endregion
}
