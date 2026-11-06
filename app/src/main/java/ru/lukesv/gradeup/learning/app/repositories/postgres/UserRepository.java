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
   * @param oAuthUserId ID пользователя на стороне OAuth провайдера.
   * @return Созданный пользователь.
   */
  public User create(String oAuthUserId) {
    User createdUser = User.create(oAuthUserId);
    String sqlQuery =
        """
            INSERT INTO "user" (id, oauth_user_id)
                VALUES (:id, :oAuthUserId);""";
    this.jdbcClient
        .sql(sqlQuery)
        .param("id", createdUser.getId())
        .param("oAuthUserId", createdUser.getOAuthUserId())
        .update();
    return createdUser;
  }

  /**
   * Возвращает пользователя по ID на стороне OAuth провайдера.
   *
   * @param oAuthUserId ID пользователя на стороне OAuth провайдера.
   * @return Пользователь с указанным ID на стороне OAuth провайдера.
   */
  public Optional<User> getByOAuthUserId(String oAuthUserId) {
    String sqlQuery =
        """
            SELECT id, oauth_user_id
            FROM "user"
            WHERE oauth_user_id = :oAuthUserId;""";
    return this.jdbcClient
        .sql(sqlQuery)
        .param("oAuthUserId", oAuthUserId)
        .query(User.class)
        .optional();
  }

  // endregion
}
