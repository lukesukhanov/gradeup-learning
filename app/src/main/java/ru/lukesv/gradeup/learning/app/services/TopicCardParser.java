package ru.lukesv.gradeup.learning.app.services;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.jspecify.annotations.Nullable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import ru.lukesv.gradeup.learning.app.codes.error.GradeupLearningServiceErrors;
import ru.lukesv.gradeup.learning.app.constants.GradeupLearningServiceErrorDataKeys;
import ru.lukesv.gradeup.learning.app.enums.TopicCardType;
import ru.lukesv.shared.starters.service.exceptions.ServiceException;

/** Парсер карточек топика. */
@Service
public class TopicCardParser {
  // region Constants

  /** Разделитель однострочной карточки. */
  private static final String CARD_SEPARATOR = " :: ";

  /** Разделитель многострочной карточки. */
  private static final String MULTILINE_SEPARATOR = "?";

  /** Префикс маркера блока. */
  private static final String BLOCK_ID_PREFIX = "<!--b:";

  /** Маркер блока в конце блока. */
  private static final Pattern BLOCK_ID_SUFFIX = Pattern.compile("\\s*<!--b:([0-9a-z]{8})-->\\s*$");

  // endregion
  // region Public

  /**
   * Разбирает содержимое топика на карточки.
   *
   * @param content Содержимое топика.
   * @return Карточки топика.
   * @throws ServiceException В случае ошибки разметки карточек.
   */
  public List<ParsedTopicCard> parse(String content) {
    List<String> blocks = this.splitBlocks(content);
    List<ParsedTopicCard> cards = new ArrayList<>();
    Set<String> blockIds = new HashSet<>();

    for (int blockIndex = 0; blockIndex < blocks.size(); blockIndex++) {
      String block = blocks.get(blockIndex);

      if (this.isIgnoredBlock(block)) {
        continue;
      }

      Marker marker = this.extractMarker(block);
      CardParts cardParts = this.parseCard(marker.content());

      if (cardParts == null) {
        continue;
      }

      if (marker.malformed()) {
        throw this.invalidBlockId(blockIndex);
      }

      String blockId = marker.blockId();

      if (blockId == null) {
        throw this.missingBlockId(blockIndex);
      }

      if (!blockIds.add(blockId)) {
        throw this.duplicateBlockId(blockId);
      }

      cards.add(
          ParsedTopicCard.of(blockId, cardParts.type(), cardParts.question(), cardParts.answer()));
    }

    return Collections.unmodifiableList(cards);
  }

  // endregion
  // region Private

  /**
   * Разбивает содержимое топика на блоки.
   *
   * @param content Содержимое топика.
   * @return Блоки содержимого топика.
   */
  private List<String> splitBlocks(String content) {
    String normalizedContent = content.replace("\r\n", "\n").replace('\r', '\n');
    List<String> blocks = new ArrayList<>();
    StringBuilder currentBlock = new StringBuilder();
    String fence = null;

    for (String line : normalizedContent.split("\n", -1)) {
      String trimmedLine = line.trim();

      if (fence != null) {
        appendLine(currentBlock, line);

        if (trimmedLine.startsWith(fence)) {
          fence = null;
        }

        continue;
      }

      if (trimmedLine.startsWith("```") || trimmedLine.startsWith("~~~")) {
        appendLine(currentBlock, line);
        fence = trimmedLine.startsWith("```") ? "```" : "~~~";
        continue;
      }

      if (trimmedLine.isEmpty()) {
        finishBlock(blocks, currentBlock);
        continue;
      }

      appendLine(currentBlock, line);
    }

    finishBlock(blocks, currentBlock);
    return Collections.unmodifiableList(blocks);
  }

  /**
   * Проверяет, нужно ли пропустить блок при разборе карточек.
   *
   * @param block Блок содержимого топика.
   * @return Нужно ли пропустить блок?
   */
  private boolean isIgnoredBlock(String block) {
    String firstLine = block.lines().findFirst().orElse("").stripLeading();
    return firstLine.startsWith("#")
        || firstLine.startsWith("|")
        || firstLine.startsWith("```")
        || firstLine.startsWith("~~~");
  }

  /**
   * Извлекает маркер блока из конца блока.
   *
   * @param block Блок содержимого топика.
   * @return Содержимое блока без маркера и найденный маркер.
   */
  private Marker extractMarker(String block) {
    Matcher matcher = BLOCK_ID_SUFFIX.matcher(block);

    if (matcher.find()) {
      if (block.indexOf(BLOCK_ID_PREFIX) != block.lastIndexOf(BLOCK_ID_PREFIX)) {
        return new Marker(block, null, true);
      }

      String content = block.substring(0, matcher.start()).stripTrailing();
      return new Marker(content, matcher.group(1), false);
    }

    return new Marker(block, null, block.contains(BLOCK_ID_PREFIX));
  }

  /**
   * Разбирает блок содержимого топика как карточку.
   *
   * @param block Блок содержимого топика.
   * @return Разобранная карточка или {@code null}, если блок не является карточкой.
   */
  private @Nullable CardParts parseCard(String block) {
    int multilineSeparatorIndex = this.findMultilineSeparator(block);

    if (multilineSeparatorIndex >= 0) {
      String[] lines = block.split("\n", -1);
      String question =
          String.join("\n", Arrays.copyOfRange(lines, 0, multilineSeparatorIndex)).strip();
      String answer =
          String.join("\n", Arrays.copyOfRange(lines, multilineSeparatorIndex + 1, lines.length))
              .strip();

      if (question.isEmpty() || answer.isEmpty()) {
        return null;
      }

      return new CardParts(TopicCardType.MULTILINE, question, answer);
    }

    if (block.indexOf('\n') >= 0) {
      return null;
    }

    int separatorIndex = this.findBasicSeparator(block);

    if (separatorIndex < 0) {
      return null;
    }

    String question = block.substring(0, separatorIndex).strip();
    String answer = block.substring(separatorIndex + CARD_SEPARATOR.length()).strip();

    if (question.isEmpty() || answer.isEmpty()) {
      return null;
    }

    return new CardParts(TopicCardType.BASIC, question, answer);
  }

  /**
   * Ищет строку-разделитель многострочной карточки.
   *
   * @param block Блок содержимого топика.
   * @return Индекс строки-разделителя или {@code -1}.
   */
  private int findMultilineSeparator(String block) {
    String[] lines = block.split("\n", -1);
    String fence = null;

    for (int lineIndex = 0; lineIndex < lines.length; lineIndex++) {
      String trimmedLine = lines[lineIndex].trim();

      if (fence != null) {
        if (trimmedLine.startsWith(fence)) {
          fence = null;
        }

        continue;
      }

      if (trimmedLine.startsWith("```") || trimmedLine.startsWith("~~~")) {
        fence = trimmedLine.startsWith("```") ? "```" : "~~~";
        continue;
      }

      if (trimmedLine.equals(MULTILINE_SEPARATOR)) {
        return lineIndex;
      }
    }

    return -1;
  }

  /**
   * Ищет разделитель однострочной карточки.
   *
   * @param block Блок содержимого топика.
   * @return Индекс разделителя или {@code -1}.
   */
  private int findBasicSeparator(String block) {
    boolean inInlineCode = false;

    for (int index = 0; index <= block.length() - CARD_SEPARATOR.length(); index++) {
      char currentChar = block.charAt(index);

      if (currentChar == '`') {
        inInlineCode = !inInlineCode;
        continue;
      }

      if (!inInlineCode
          && block.startsWith(CARD_SEPARATOR, index)
          && (index == 0 || block.charAt(index - 1) != '\\')) {
        return index;
      }
    }

    return -1;
  }

  /**
   * Добавляет строку к текущему блоку.
   *
   * @param block Текущий блок.
   * @param line Строка.
   */
  private static void appendLine(StringBuilder block, String line) {
    if (block.length() > 0) {
      block.append('\n');
    }

    block.append(line);
  }

  /**
   * Завершает текущий блок.
   *
   * @param blocks Список блоков.
   * @param block Текущий блок.
   */
  private static void finishBlock(List<String> blocks, StringBuilder block) {
    String blockValue = block.toString().strip();

    if (!blockValue.isEmpty()) {
      blocks.add(blockValue);
    }

    block.setLength(0);
  }

  /**
   * Создаёт ошибку отсутствия ID блока.
   *
   * @param blockIndex Индекс блока.
   * @return Ошибка.
   */
  private ServiceException missingBlockId(int blockIndex) {
    return new ServiceException(
        HttpStatus.BAD_REQUEST,
        GradeupLearningServiceErrors.TOPIC_CARD_BLOCK_ID_MISSING,
        Map.of(GradeupLearningServiceErrorDataKeys.BLOCK_INDEX, blockIndex));
  }

  /**
   * Создаёт ошибку некорректного ID блока.
   *
   * @param blockIndex Индекс блока.
   * @return Ошибка.
   */
  private ServiceException invalidBlockId(int blockIndex) {
    return new ServiceException(
        HttpStatus.BAD_REQUEST,
        GradeupLearningServiceErrors.TOPIC_CARD_BLOCK_ID_INVALID,
        Map.of(GradeupLearningServiceErrorDataKeys.BLOCK_INDEX, blockIndex));
  }

  /**
   * Создаёт ошибку повторяющегося ID блока.
   *
   * @param blockId ID блока.
   * @return Ошибка.
   */
  private ServiceException duplicateBlockId(String blockId) {
    return new ServiceException(
        HttpStatus.BAD_REQUEST,
        GradeupLearningServiceErrors.TOPIC_CARD_BLOCK_ID_DUPLICATE,
        Map.of(GradeupLearningServiceErrorDataKeys.BLOCK_ID, blockId));
  }

  // endregion
  // region Types

  /** Результат извлечения маркера блока. */
  private record Marker(String content, @Nullable String blockId, boolean malformed) {}

  /** Разобранная карточка. */
  private record CardParts(TopicCardType type, String question, String answer) {}

  // endregion
}
