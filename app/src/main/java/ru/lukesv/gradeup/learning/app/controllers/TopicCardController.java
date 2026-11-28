package ru.lukesv.gradeup.learning.app.controllers;

import java.util.List;
import java.util.Objects;
import java.util.UUID;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.Nullable;
import org.springframework.http.CacheControl;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import ru.lukesv.gradeup.learning.app.dtos.response.GetRepetitionTopicCardsResponseDTO;
import ru.lukesv.gradeup.learning.app.dtos.service.RepetitionCardDTO;
import ru.lukesv.gradeup.learning.app.ids.TopicId;
import ru.lukesv.gradeup.learning.app.services.TopicCardManager;
import ru.lukesv.gradeup.learning.app.services.UserService;
import ru.lukesv.shared.ids.UserId;

/** Контроллер для работы с карточками топиков. */
@RestController
@Validated
@RequiredArgsConstructor(access = AccessLevel.PACKAGE)
public class TopicCardController {
  // region Dependencies

  private final TopicCardManager topicCardManager;

  private final UserService userService;

  // endregion
  // region API

  /**
   * Возвращает карточки топиков в случайном порядке для повторения.
   *
   * @param accessToken Access токен.
   * @param topicIds ID топиков или {@code null}, если нужны карточки всех топиков.
   * @return Ответ.
   */
  @GetMapping("/api/v1/me/repetition/cards")
  ResponseEntity<GetRepetitionTopicCardsResponseDTO> getRepetitionTopicCards(
      @AuthenticationPrincipal Jwt accessToken,
      @RequestParam(name = "topicIds", required = false) @Nullable List<UUID> topicIds) {
    String oAuthUserId = Objects.requireNonNull(accessToken.getSubject());
    UserId currentUserId = this.userService.getOrCreateByOAuthUserId(oAuthUserId);
    List<TopicId> selectedTopicIds =
        topicIds == null ? null : topicIds.stream().map(TopicId::of).toList();
    List<RepetitionCardDTO> cards =
        this.topicCardManager.getShuffledTopicCards(currentUserId, selectedTopicIds);
    GetRepetitionTopicCardsResponseDTO responseBody = GetRepetitionTopicCardsResponseDTO.of(cards);
    return ResponseEntity.ok().cacheControl(CacheControl.noStore()).body(responseBody);
  }

  // endregion
}
