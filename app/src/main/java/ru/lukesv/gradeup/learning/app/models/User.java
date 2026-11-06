package ru.lukesv.gradeup.learning.app.models;

import java.util.UUID;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import ru.lukesv.shared.ids.WithUserId;

/** Пользователь. */
@RequiredArgsConstructor(access = AccessLevel.PRIVATE)
@Builder(access = AccessLevel.PRIVATE)
@Getter
public class User implements WithUserId {
  // region Fields

  /** ID. */
  private final UUID id;

  /** ID пользователя на стороне OAuth провайдера. */
  private final String oauthUserId;

  // endregion
  // region Public

  @Override
  public UUID getUserId() {
    return this.id;
  }

  // endregion
  // region Factories

  public static User create(String oauthUserId) {
    return User.builder().id(UUID.randomUUID()).oauthUserId(oauthUserId).build();
  }

  // endregion
}
