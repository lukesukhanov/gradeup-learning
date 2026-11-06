package ru.lukesv.gradeup.learning.app.controllers;

import java.util.List;
import java.util.Objects;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import ru.lukesv.gradeup.learning.app.dtos.response.GetUserTopicsResponseDTO;
import ru.lukesv.gradeup.learning.app.dtos.service.TopicDTO;
import ru.lukesv.gradeup.learning.app.dtos.service.UserDTO;
import ru.lukesv.gradeup.learning.app.services.TopicService;
import ru.lukesv.gradeup.learning.app.services.UserService;
import ru.lukesv.shared.ids.UserId;

/** Контроллер для работы с топиками. */
@RestController
@Validated
@RequiredArgsConstructor(access = AccessLevel.PACKAGE)
public class TopicController {
  // region Dependencies

  private final TopicService topicService;

  private final UserService userService;

  // endregion
  // region API

  /**
   * Возвращает топики, принадлежащие текущему пользователю.
   *
   * @param accessToken Access токен.
   * @return Ответ.
   */
  @GetMapping("/api/v1/me/topics")
  ResponseEntity<?> getCurrentUserTopics(@AuthenticationPrincipal Jwt accessToken) {
    String oAuthUserId = Objects.requireNonNull(accessToken.getSubject());
    UserDTO currentUser = this.userService.getOrCreateByOAuthUserId(oAuthUserId);
    List<TopicDTO> userTopics = this.topicService.getByOwnerId(UserId.of(currentUser));
    GetUserTopicsResponseDTO responseBody = GetUserTopicsResponseDTO.of(userTopics);
    return ResponseEntity.ok(responseBody);
  }

  // endregion
}
