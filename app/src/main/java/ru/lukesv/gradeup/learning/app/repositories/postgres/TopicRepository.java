package ru.lukesv.gradeup.learning.app.repositories.postgres;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.Nullable;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;
import ru.lukesv.gradeup.learning.app.ids.TopicId;
import ru.lukesv.gradeup.learning.app.models.ShortTopic;
import ru.lukesv.gradeup.learning.app.models.Topic;
import ru.lukesv.shared.ids.UserId;
import ru.lukesv.shared.starters.service.annotations.OptimisticLock;
import ru.lukesv.shared.utils.SqlUtils;

/** Репозиторий для работы с топиками. */
@Repository
@RequiredArgsConstructor(access = AccessLevel.PACKAGE)
public class TopicRepository {
  // region Dependencies

  private final JdbcClient jdbcClient;

  // endregion
  // region Public

  /**
   * Есть ли у топика дочерний топик?
   *
   * @param topicId ID топика.
   * @return Есть ли у топика дочерний топик?
   */
  public boolean childTopicExists(TopicId topicId) {
    String sqlQuery =
        """
        SELECT EXISTS (
            SELECT 1
            FROM topic
            WHERE parent_id = :parentId
        );
        """;
    return this.jdbcClient
        .sql(sqlQuery)
        .param("parentId", topicId.getValue())
        .query(Boolean.class)
        .single();
  }

  /**
   * Создаёт топик.
   *
   * @param ownerId ID владельца.
   * @param parentId ID родительского топика.
   * @param title Название топика.
   * @return ID созданного топика.
   */
  public TopicId create(UserId ownerId, @Nullable TopicId parentId, String title) {
    TopicId createdTopicId = TopicId.of(UUID.randomUUID());
    String sqlQuery =
        """
        INSERT INTO topic (id, owner_id, parent_id, title, content)
            VALUES (:id, :ownerId, :parentId, :title, '');
        """;
    this.jdbcClient
        .sql(sqlQuery)
        .param("id", createdTopicId.getValue())
        .param("ownerId", ownerId.getValue())
        .param("parentId", parentId == null ? null : parentId.getValue())
        .param("title", title)
        .update();
    return createdTopicId;
  }

  /**
   * Удаляет топик.
   *
   * @param ownerId ID владельца.
   * @param topicId ID топика.
   * @param version Версия данных.
   * @return Число изменённых записей.
   */
  @OptimisticLock
  public int delete(UserId ownerId, TopicId topicId, long version) {
    String sqlQuery =
        """
        DELETE FROM topic
        WHERE
            id = :id
            AND owner_id = :ownerId
            AND version = :version;
        """;
    return this.jdbcClient
        .sql(sqlQuery)
        .param("id", topicId.getValue())
        .param("ownerId", ownerId.getValue())
        .param("version", version)
        .update();
  }

  /**
   * Существует ли топик?
   *
   * @param ownerId ID владельца.
   * @param topicId ID топика.
   * @return Существует ли топик?
   */
  public boolean exists(UserId ownerId, TopicId topicId) {
    String sqlQuery =
        """
        SELECT EXISTS (
            SELECT 1
            FROM topic
            WHERE
                id = :id
                AND owner_id = :ownerId
        );
        """;
    return this.jdbcClient
        .sql(sqlQuery)
        .param("id", topicId.getValue())
        .param("ownerId", ownerId.getValue())
        .query(Boolean.class)
        .single();
  }

  /**
   * Существует ли топик?
   *
   * @param ownerId ID владельца.
   * @param parentId ID родительского топика.
   * @param title Название топика.
   * @return Существует ли топик?
   */
  public boolean exists(UserId ownerId, @Nullable TopicId parentId, String title) {
    String sqlQuery =
        parentId == null
            ? """
            SELECT EXISTS (
                SELECT 1
                FROM topic
                WHERE
                    owner_id = :ownerId
                    AND parent_id IS NULL
                    AND title = :title
            );
            """
            : """
            SELECT EXISTS (
                SELECT 1
                FROM topic
                WHERE
                    owner_id = :ownerId
                    AND parent_id = :parentId
                    AND title = :title
            );
            """;
    JdbcClient.StatementSpec statementSpec =
        this.jdbcClient.sql(sqlQuery).param("ownerId", ownerId.getValue()).param("title", title);

    if (parentId != null) {
      statementSpec = statementSpec.param("parentId", parentId.getValue());
    }

    return statementSpec.query(Boolean.class).single();
  }

  /**
   * Возвращает топики, принадлежащие указанному пользователю.
   *
   * @param ownerId ID владельца.
   * @return Топики, принадлежащие указанному пользователю.
   */
  public List<ShortTopic> get(UserId ownerId) {
    String sqlQuery =
        """
        SELECT id, parent_id, title
        FROM topic
        WHERE owner_id = :ownerId;
        """;
    return this.jdbcClient
        .sql(sqlQuery)
        .param("ownerId", ownerId.getValue())
        .query(ShortTopic.class)
        .list()
        .stream()
        .filter(Objects::nonNull)
        .toList();
  }

  /**
   * Возвращает топик по ID.
   *
   * @param ownerId ID владельца.
   * @param topicId ID топика.
   * @return Топик.
   */
  public Optional<Topic> get(UserId ownerId, TopicId topicId) {
    String sqlQuery =
        """
        SELECT id, parent_id, title, content, version
        FROM topic
        WHERE
            id = :id
            AND owner_id = :ownerId;
        """;
    return this.jdbcClient
        .sql(sqlQuery)
        .param("id", topicId.getValue())
        .param("ownerId", ownerId.getValue())
        .query(Topic.class)
        .optional();
  }

  /**
   * Обновляет топик.
   *
   * @param topicId ID топика.
   * @param fieldsToUpdate Поля, которые надо обновить.
   * @param version Версия данных.
   * @return Число изменённых записей.
   */
  @OptimisticLock
  public int patch(TopicId topicId, Map<String, Object> fieldsToUpdate, long version) {
    String fieldsToUpdateString = SqlUtils.prepareFieldsToUpdate(fieldsToUpdate.keySet());
    String sqlQuery =
        """
            UPDATE topic
            SET %s
            WHERE
                id = :id
                AND version = :version
        """
            .formatted(fieldsToUpdateString);
    JdbcClient.StatementSpec statementSpec =
        this.jdbcClient.sql(sqlQuery).param("id", topicId.getValue()).param("version", version);

    for (String fieldToUpdate : fieldsToUpdate.keySet()) {
      statementSpec = statementSpec.param(fieldToUpdate, fieldsToUpdate.get(fieldToUpdate));
    }

    return statementSpec.update();
  }

  // endregion
}
