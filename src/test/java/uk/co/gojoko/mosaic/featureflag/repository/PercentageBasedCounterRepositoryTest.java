package uk.co.gojoko.mosaic.featureflag.repository;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import lombok.SneakyThrows;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import uk.co.gojoko.mosaic.featureflag.IntegrationTest;
import uk.co.gojoko.mosaic.featureflag.entity.PercentageBasedCounter;

class PercentageBasedCounterRepositoryTest extends IntegrationTest {

  @Autowired private PercentageBasedCounterRepository percentageBasedCounterRepository;

  @Test
  @DisplayName("No counter increment after just creating the entry in table")
  void noCounterIncrementJustAfterSaving() {
    var featureFlagKey = "feature-flag-with-counter";
    var counterEntity = PercentageBasedCounter.builder().featureFlagKey(featureFlagKey).build();
    var counterEntityFromDb = percentageBasedCounterRepository.save(counterEntity);

    assertAll(
        () -> assertNotNull(counterEntityFromDb),
        () -> assertNull(counterEntityFromDb.getCounter()));
  }

  @Test
  @DisplayName("counter increment twice after just updating the entity twice")
  void updateAndVerifyCounter() {
    var featureFlagKey = "another-feature-flag-with-counter";
    var counterEntity = PercentageBasedCounter.builder().featureFlagKey(featureFlagKey).build();
    percentageBasedCounterRepository.save(counterEntity);

    percentageBasedCounterRepository.update(counterEntity);
    var counterEntityFromDb = percentageBasedCounterRepository.update(counterEntity);

    assertAll(
        () -> assertNotNull(counterEntityFromDb),
        () -> assertEquals(2, counterEntityFromDb.getCounter()));
  }

  @SneakyThrows
  @Test
  @DisplayName("counter increment 10 after updating the entity 100 times by 100 parallel threads")
  void updateAndVerifyCounterAfterRunningParallelThreads() {
    var featureFlagKey = "parallel-feature-flag-with-counter";

    percentageBasedCounterRepository.save(
        PercentageBasedCounter.builder().featureFlagKey(featureFlagKey).build());

    ExecutorService executorService = Executors.newFixedThreadPool(100);
    for (int job = 0; job < 100; job++) {
      executorService.submit(
          () ->
              percentageBasedCounterRepository.update(
                  PercentageBasedCounter.builder().featureFlagKey(featureFlagKey).build()));
    }
    executorService.shutdown();
    var terminatedCorrectly = executorService.awaitTermination(3, TimeUnit.SECONDS);

    var updatedCounterEntity = percentageBasedCounterRepository.get(featureFlagKey);

    assertTrue(terminatedCorrectly);
    assertNotNull(updatedCounterEntity);
    assertEquals(100, updatedCounterEntity.getCounter());
  }
}
