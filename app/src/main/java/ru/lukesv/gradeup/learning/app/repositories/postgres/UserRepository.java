package ru.lukesv.gradeup.learning.app.repositories.postgres;

import java.util.Optional;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;
import ru.lukesv.gradeup.learning.app.models.User;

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
   * @return Созданный пользователь.
   */
  public User create(String oauthUserId) {
    User createdUser = User.create(oauthUserId);
    String sqlQuery =
        """
            INSERT INTO "user" (id, oauth_user_id)
                VALUES (:id, :oAuthUserId);""";
    this.jdbcClient
        .sql(sqlQuery)
        .param("id", createdUser.getId())
        .param("oAuthUserId", createdUser.getOauthUserId())
        .update();
    return createdUser;
  }

  /**
   * Возвращает пользователя по ID на стороне OAuth провайдера.
   *
   * @param oauthUserId ID пользователя на стороне OAuth провайдера.
   * @return Пользователь с указанным ID на стороне OAuth провайдера.
   */
  public Optional<User> getByOAuthUserId(String oauthUserId) {
    String sqlQuery =
        """
            SELECT id, oauth_user_id
            FROM "user"
            WHERE oauth_user_id = :oauthUserId;""";
    return this.jdbcClient
        .sql(sqlQuery)
        .param("oauthUserId", oauthUserId)
        .query(User.class)
        .optional();
  }

  // endregion
}
