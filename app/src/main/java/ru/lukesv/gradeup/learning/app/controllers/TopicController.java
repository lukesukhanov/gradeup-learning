package ru.lukesv.gradeup.learning.app.controllers;

import java.util.List;
import java.util.Objects;
import java.util.UUID;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;
import ru.lukesv.gradeup.learning.app.dtos.response.GetUserTopicsResponseDTO;
import ru.lukesv.gradeup.learning.app.dtos.service.TopicDTO;
import ru.lukesv.gradeup.learning.app.services.TopicService;
import ru.lukesv.gradeup.learning.app.validators.request.GetUserTopicsRequestValidator;

/** Контроллер для работы с топиками. */
@RestController
@Validated
@RequiredArgsConstructor(access = AccessLevel.PACKAGE)
public class TopicController {
  // region Dependencies

  private final GetUserTopicsRequestValidator getUserTopicsRequestValidator;

  private final TopicService topicService;

  // endregion
  // region API

  /**
   * Возвращает топики, принадлежащие указанному пользователю.
   *
   * @param accessToken Access токен.
   * @param userId ID владельца.
   * @return Ответ.
   */
  @GetMapping("/api/v1/users/{userId}/topics")
  ResponseEntity<?> getUserTopics(
      @AuthenticationPrincipal Jwt accessToken, @PathVariable UUID userId) {
    String oAuthUserId = Objects.requireNonNull(accessToken.getSubject());
    GetUserTopicsRequestValidator.Result validationResult =
        this.getUserTopicsRequestValidator.validate(oAuthUserId, userId);
    List<TopicDTO> userTopics = this.topicService.getByOwnerId(validationResult.getUserId());
    GetUserTopicsResponseDTO responseBody = GetUserTopicsResponseDTO.of(userTopics);
    return ResponseEntity.ok(responseBody);
  }

  // endregion
}
