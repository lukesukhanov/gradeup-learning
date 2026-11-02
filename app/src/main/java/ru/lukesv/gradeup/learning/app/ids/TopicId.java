package ru.lukesv.gradeup.learning.app.ids;

import java.util.UUID;
import lombok.EqualsAndHashCode;
import lombok.experimental.SuperBuilder;
import ru.lukesv.shared.ids.Id;

/** ID топика. */
@SuperBuilder
@EqualsAndHashCode(onlyExplicitlyIncluded = true, callSuper = true)
public class TopicId extends Id {
  // region Constructors

  private TopicId(UUID value) {
    super(value);
  }

  // endregion
  // region Factories

  public static TopicId of(UUID value) {

    return TopicId.builder().value(value).build();
  }

  public static TopicId of(WithTopicId modelWithId) {

    return TopicId.builder().value(modelWithId.getTopicId()).build();
  }

  // endregion
}
