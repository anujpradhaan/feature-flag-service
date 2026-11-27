package uk.co.gojoko.mosaic.featureflag.repository;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import uk.co.gojoko.mosaic.featureflag.IntegrationTest;
import uk.co.gojoko.mosaic.featureflag.entity.PercentageBasedRollout;

class PercentageBasedRolloutRepositoryTest extends IntegrationTest {

  @Autowired private PercentageBasedRolloutRepository percentageBasedRolloutRepository;

  @Test
  @DisplayName("save percentage value for the feature flag")
  void savePercentageValueForTheFeatureFlag() {
    var featureFlagKey = "feature-flag-key";
    var percentageValue = 2.5d;
    var percentageBasedRolloutEntity =
        PercentageBasedRollout.builder()
            .featureFlagKey(featureFlagKey)
            .percentageValue(percentageValue)
            .build();
    var savedEntity = percentageBasedRolloutRepository.save(percentageBasedRolloutEntity);

    assertAll(
        () -> assertNotNull(savedEntity),
        () -> assertEquals(percentageValue, savedEntity.getPercentageValue()));
  }
}
