package ru.lukesv.gradeup.learning.app.repositories.postgres;

import java.util.List;
import java.util.Objects;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;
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
   * Возвращает топики, принадлежащие указанному пользователю.
   *
   * @param ownerId ID владельца.
   * @return Топики, принадлежащие указанному пользователю.
   */
  public List<Topic> getByOwnerId(UserId ownerId) {
    String sqlQuery =
        """
            SELECT id, owner_id, parent_id, title
            FROM "user"
            WHERE owner_id = :ownerId;""";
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
