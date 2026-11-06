package ru.lukesv.gradeup.learning.app.repositories.postgres;

import java.util.List;
import java.util.Objects;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.Nullable;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;
import ru.lukesv.gradeup.learning.app.ids.TopicId;
import ru.lukesv.gradeup.learning.app.models.Topic;
import ru.lukesv.shared.ids.UserId;

/** Репозиторий для работы с топиками. */
@Repository
@RequiredArgsConstructor(access = AccessLevel.PACKAGE)
public class TopicRepository {
  // region Dependencies

  private final JdbcClient jdbcClient;

  // endregion
  // region Public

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
                    AND title = :title;
            """
            : """
            SELECT EXISTS (
                SELECT 1
                FROM topic
                WHERE
                    owner_id = :ownerId
                    AND parent_id = :parentId
                    AND title = :title;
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
  public List<Topic> getByOwnerId(UserId ownerId) {
    String sqlQuery =
        """
        SELECT id, owner_id, parent_id, title
        FROM topic
        WHERE owner_id = :ownerId;
        """;
    return this.jdbcClient
        .sql(sqlQuery)
        .param("ownerId", ownerId.getValue())
        .query(Topic.class)
        .list()
        .stream()
        .filter(Objects::nonNull)
        .toList();
  }

  // endregion
}
