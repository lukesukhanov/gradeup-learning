package ru.lukesv.gradeup.learning.app;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

/** Основной класс сервиса. */
@SpringBootApplication
@ConfigurationPropertiesScan
class GradeUpLearningApp {
  // region Public static

  /** Основной метод сервиса. */
  static void main(String[] args) {
    SpringApplication.run(GradeUpLearningApp.class, args);
  }

  // endregion
}
