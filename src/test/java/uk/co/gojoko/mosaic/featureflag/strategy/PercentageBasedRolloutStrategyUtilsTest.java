package uk.co.gojoko.mosaic.featureflag.strategy;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.UUID;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

public class PercentageBasedRolloutStrategyUtilsTest {

  @Test
  @DisplayName("Percentage based rollout counter method")
  void percentageBasedRolloutCounter() {
    int iterations = 100;
    double rolloutPercentage = 0.2;
    int enabled = 0;
    for (int i = 0; i < iterations; i++) {
      var response =
          PercentageBasedRolloutStrategyUtils.shouldEnableFeatureByCounter(rolloutPercentage, i);
      if (response) {
        enabled += 1;
      }
    }
    assertTrue(enabled == 20);
  }

  @Test
  @DisplayName("Return false if percentage is 0")
  void returnFalseIfPercentageIs0() {
    var response = PercentageBasedRolloutStrategyUtils.shouldEnableFeatureByCounter(0.0, 1);
    assertTrue(response == false);
  }

  @Test
  @DisplayName("Percentage based rollout hashing, result within 1% of rollout percentage")
  void percentageBasedRolloutHashing() {
    int iterations = 10000;
    double rolloutPercentage = 0.2;
    int enabled = 0;
    for (int i = 0; i < iterations; i++) {
      var response =
          PercentageBasedRolloutStrategyUtils.shouldEnableFeatureByHashing(
              rolloutPercentage, UUID.randomUUID().toString());
      if (response) {
        enabled += 1;
      }
    }
    double enabledPercentage = (double) enabled / iterations * 100;
    System.out.println(enabledPercentage);
    assertTrue(19 < enabledPercentage);
    assertTrue(enabledPercentage < 21);
  }
}
