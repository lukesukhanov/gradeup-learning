package ru.lukesv.gradeup.learning.app.dtos.service;

import java.util.UUID;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import ru.lukesv.gradeup.learning.app.models.User;
import ru.lukesv.shared.ids.WithUserId;

/** Пользователь. */
@RequiredArgsConstructor(access = AccessLevel.PRIVATE)
@Builder(access = AccessLevel.PRIVATE)
@Getter
public class UserDTO implements WithUserId {
  // region Fields

  /** ID. */
  private final UUID id;

  /** ID пользователя на стороне OAuth провайдера. */
  private final String oAuthUserId;

  // endregion
  // region Public

  @Override
  public UUID getUserId() {
    return this.id;
  }

  // endregion
  // region Factories

  public static UserDTO of(User user) {
    return UserDTO.builder().id(user.getId()).oAuthUserId(user.getOauthUserId()).build();
  }

  // endregion
}
