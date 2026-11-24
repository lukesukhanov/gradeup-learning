package ru.lukesv.gradeup.learning.app.repositories.postgres;

import java.util.List;
import java.util.UUID;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;
import ru.lukesv.gradeup.learning.app.enums.TopicCardType;
import ru.lukesv.gradeup.learning.app.ids.TopicId;
import ru.lukesv.gradeup.learning.app.models.TopicCard;

/** Репозиторий для работы с карточками топиков. */
@Repository
@RequiredArgsConstructor(access = AccessLevel.PACKAGE)
public class TopicCardRepository {
  // region Dependencies

  private final JdbcClient jdbcClient;

  // endregion
  // region Public

  /**
   * Возвращает карточки топика.
   *
   * @param topicId ID топика.
   * @return Карточки топика.
   */
  public List<TopicCard> getByTopicId(TopicId topicId) {
    String sqlQuery =
        """
        SELECT id, topic_id, block_id, type, question, answer
        FROM topic_card
        WHERE topic_id = :topicId
        ORDER BY created_date, id;
        """;
    return this.jdbcClient
        .sql(sqlQuery)
        .param("topicId", topicId.getValue())
        .query(
            (resultSet, rowNum) ->
                TopicCard.of(
                    resultSet.getObject("id", UUID.class),
                    resultSet.getObject("topic_id", UUID.class),
                    resultSet.getString("block_id"),
                    TopicCardType.valueOf(resultSet.getString("type")),
                    resultSet.getString("question"),
                    resultSet.getString("answer")))
        .list();
  }

  /**
   * Создаёт или обновляет карточку топика.
   *
   * @param topicId ID топика.
   * @param blockId ID блока в тексте топика.
   * @param type Тип карточки.
   * @param question Вопрос.
   * @param answer Ответ.
   */
  public void upsert(
      TopicId topicId, String blockId, TopicCardType type, String question, String answer) {
    String sqlQuery =
        """
        INSERT INTO topic_card (id, topic_id, block_id, type, question, answer)
            VALUES (
                :id,
                :topicId,
                :blockId,
                :type::topic_card_type,
                :question,
                :answer
            )
        ON CONFLICT (topic_id, block_id)
        DO UPDATE
            SET
                type = EXCLUDED.type,
                question = EXCLUDED.question,
                answer = EXCLUDED.answer;
        """;
    this.jdbcClient
        .sql(sqlQuery)
        .param("id", UUID.randomUUID())
        .param("topicId", topicId.getValue())
        .param("blockId", blockId)
        .param("type", type.name())
        .param("question", question)
        .param("answer", answer)
        .update();
  }

  /**
   * Удаляет карточку топика.
   *
   * @param topicId ID топика.
   * @param blockId ID блока в тексте топика.
   */
  public void delete(TopicId topicId, String blockId) {
    String sqlQuery =
        """
        DELETE FROM topic_card
        WHERE
            topic_id = :topicId
            AND block_id = :blockId;
        """;
    this.jdbcClient
        .sql(sqlQuery)
        .param("topicId", topicId.getValue())
        .param("blockId", blockId)
        .update();
  }

  // endregion
}
