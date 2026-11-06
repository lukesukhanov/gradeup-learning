package ru.lukesv.gradeup.learning.app.repositories.postgres;

import java.util.Optional;
import java.util.UUID;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;
import ru.lukesv.shared.ids.UserId;

/** Репозиторий для работы с пользователями. */
@Repository
@RequiredArgsConstructor(access = AccessLevel.PACKAGE)
public class UserRepository {
  // region Dependencies

  private final JdbcClient jdbcClient;

  // endregion
  // region Public

  /**
   * Создаёт пользователя с указанным ID на стороне OAuth провайдера.
   *
   * @param oauthUserId ID пользователя на стороне OAuth провайдера.
   * @return ID созданного пользователя.
   */
  public UserId create(String oauthUserId) {
    UserId createdUserId = UserId.of(UUID.randomUUID());
    String sqlQuery =
        """
        INSERT INTO "user" (id, oauth_user_id)
            VALUES (:id, :oauthUserId);
        """;
    this.jdbcClient
        .sql(sqlQuery)
        .param("id", createdUserId.getValue())
        .param("oauthUserId", oauthUserId)
        .update();
    return createdUserId;
  }

  /**
   * Возвращает ID пользователя по ID на стороне OAuth провайдера.
   *
   * @param oauthUserId ID пользователя на стороне OAuth провайдера.
   * @return ID пользователя.
   */
  public Optional<UserId> getByOAuthUserId(String oauthUserId) {
    String sqlQuery =
        """
        SELECT id
        FROM "user"
        WHERE oauth_user_id = :oauthUserId;
        """;
    return this.jdbcClient
        .sql(sqlQuery)
        .param("oauthUserId", oauthUserId)
        .query(UUID.class)
        .optional()
        .map(UserId::of);
  }

  // endregion
}
