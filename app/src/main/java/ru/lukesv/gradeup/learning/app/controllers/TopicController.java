package ru.lukesv.gradeup.learning.app.controllers;

import jakarta.validation.Valid;
import java.util.List;
import java.util.Objects;
import java.util.UUID;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import ru.lukesv.gradeup.learning.app.dtos.request.CreateTopicRequestDTO;
import ru.lukesv.gradeup.learning.app.dtos.request.DeleteTopicRequestDTO;
import ru.lukesv.gradeup.learning.app.dtos.request.PatchTopicRequestDTO;
import ru.lukesv.gradeup.learning.app.dtos.response.CreateTopicResponseDTO;
import ru.lukesv.gradeup.learning.app.dtos.response.GetTopicResponseDTO;
import ru.lukesv.gradeup.learning.app.dtos.response.GetUserTopicsResponseDTO;
import ru.lukesv.gradeup.learning.app.dtos.response.PatchTopicResponseDTO;
import ru.lukesv.gradeup.learning.app.dtos.service.ShortTopicDTO;
import ru.lukesv.gradeup.learning.app.ids.TopicId;
import ru.lukesv.gradeup.learning.app.services.TopicService;
import ru.lukesv.gradeup.learning.app.services.UserService;
import ru.lukesv.gradeup.learning.app.validators.CreateTopicRequestValidator;
import ru.lukesv.gradeup.learning.app.validators.DeleteTopicRequestValidator;
import ru.lukesv.gradeup.learning.app.validators.GetTopicRequestValidator;
import ru.lukesv.gradeup.learning.app.validators.PatchTopicRequestValidator;
import ru.lukesv.shared.ids.UserId;

/** Контроллер для работы с топиками. */
@RestController
@Validated
@RequiredArgsConstructor(access = AccessLevel.PACKAGE)
public class TopicController {
  // region Dependencies

  private final CreateTopicRequestValidator createTopicRequestValidator;

  private final DeleteTopicRequestValidator deleteTopicRequestValidator;

  private final GetTopicRequestValidator getTopicRequestValidator;

  private final PatchTopicRequestValidator patchTopicRequestValidator;

  private final TopicService topicService;

  private final UserService userService;

  // endregion
  // region API

  /**
   * Создаёт топик.
   *
   * @param accessToken Access токен.
   * @param requestBody Тело запроса.
   * @return Ответ.
   */
  @PostMapping("/api/v1/topics")
  ResponseEntity<CreateTopicResponseDTO> createTopic(
      @AuthenticationPrincipal Jwt accessToken,
      @Valid @RequestBody CreateTopicRequestDTO requestBody) {
    String oAuthUserId = Objects.requireNonNull(accessToken.getSubject());
    UserId currentUserId = this.userService.getOrCreateByOAuthUserId(oAuthUserId);
    CreateTopicRequestValidator.Result validationResult =
        this.createTopicRequestValidator.validate(currentUserId, requestBody);
    TopicId createdTopicId =
        this.topicService.create(
            currentUserId, validationResult.getParentId(), validationResult.getNormalizedTitle());
    CreateTopicResponseDTO responseBody = CreateTopicResponseDTO.of(createdTopicId);
    return ResponseEntity.status(HttpStatus.CREATED).body(responseBody);
  }

  /**
   * Удаляет топик.
   *
   * @param accessToken Access токен.
   * @param topicId ID топика, который надо удалить.
   * @param requestBody Тело запроса.
   * @return Ответ.
   */
  @DeleteMapping("/api/v1/topics/{topicId}")
  ResponseEntity<?> deleteTopic(
      @AuthenticationPrincipal Jwt accessToken,
      @PathVariable UUID topicId,
      @Valid @RequestBody DeleteTopicRequestDTO requestBody) {
    String oAuthUserId = Objects.requireNonNull(accessToken.getSubject());
    UserId currentUserId = this.userService.getOrCreateByOAuthUserId(oAuthUserId);
    this.deleteTopicRequestValidator.validate(currentUserId, TopicId.of(topicId), requestBody);
    this.topicService.delete(currentUserId, TopicId.of(topicId), requestBody.getVersion());
    return ResponseEntity.noContent().build();
  }

  /**
   * Возвращает топики, принадлежащие текущему пользователю.
   *
   * @param accessToken Access токен.
   * @return Ответ.
   */
  @GetMapping("/api/v1/me/topics")
  ResponseEntity<GetUserTopicsResponseDTO> getCurrentUserTopics(
      @AuthenticationPrincipal Jwt accessToken) {
    String oAuthUserId = Objects.requireNonNull(accessToken.getSubject());
    UserId currentUserId = this.userService.getOrCreateByOAuthUserId(oAuthUserId);
    List<ShortTopicDTO> userTopics = this.topicService.get(currentUserId);
    GetUserTopicsResponseDTO responseBody = GetUserTopicsResponseDTO.of(userTopics);
    return ResponseEntity.ok(responseBody);
  }

  /**
   * Возвращает топик.
   *
   * @param accessToken Access токен.
   * @param topicId ID топика.
   * @return Ответ.
   */
  @GetMapping("/api/v1/topics/{topicId}")
  ResponseEntity<GetTopicResponseDTO> getTopic(
      @AuthenticationPrincipal Jwt accessToken, @PathVariable UUID topicId) {
    String oAuthUserId = Objects.requireNonNull(accessToken.getSubject());
    UserId currentUserId = this.userService.getOrCreateByOAuthUserId(oAuthUserId);
    GetTopicRequestValidator.Result validationResult =
        this.getTopicRequestValidator.validate(currentUserId, TopicId.of(topicId));
    GetTopicResponseDTO responseBody = GetTopicResponseDTO.of(validationResult.getTopic());
    return ResponseEntity.ok(responseBody);
  }

  /**
   * Обновляет топик.
   *
   * @param accessToken Access токен.
   * @param topicId ID топика, который надо обновить.
   * @param requestBody Тело запроса.
   * @return Ответ.
   */
  @PatchMapping("/api/v1/topics/{topicId}")
  ResponseEntity<PatchTopicResponseDTO> patchTopic(
      @AuthenticationPrincipal Jwt accessToken,
      @PathVariable UUID topicId,
      @Valid @RequestBody PatchTopicRequestDTO requestBody) {
    String oAuthUserId = Objects.requireNonNull(accessToken.getSubject());
    UserId currentUserId = this.userService.getOrCreateByOAuthUserId(oAuthUserId);
    PatchTopicRequestValidator.Result validationResult =
        this.patchTopicRequestValidator.validate(currentUserId, TopicId.of(topicId), requestBody);
    boolean topicUpdated =
        this.topicService.patch(
            validationResult.getTopic(),
            validationResult.getNormalizedUpdatedTitle(),
            requestBody.getContent(),
            validationResult.getParsedCards(),
            requestBody.getVersion());
    PatchTopicResponseDTO responseBody =
        PatchTopicResponseDTO.of(
            topicUpdated ? requestBody.getVersion() + 1L : requestBody.getVersion());
    return ResponseEntity.ok(responseBody);
  }

  // endregion
}
