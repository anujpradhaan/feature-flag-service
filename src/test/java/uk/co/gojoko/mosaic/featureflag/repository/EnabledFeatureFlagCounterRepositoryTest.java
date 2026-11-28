package uk.co.gojoko.mosaic.featureflag.repository;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import uk.co.gojoko.mosaic.featureflag.IntegrationTest;
import uk.co.gojoko.mosaic.featureflag.entity.EnabledFeatureFlagCounter;

class EnabledFeatureFlagCounterRepositoryTest extends IntegrationTest {

  @Autowired private EnabledFeatureFlagCounterRepository enabledFeatureFlagCounterRepository;

  @Test
  @DisplayName("save new RequestsBasedCounter")
  void saveEnabledFeatureFlagCounter() {
    String featureFlagKey = "feature-flag-key";
    int maxEnabledCount = 100;

    EnabledFeatureFlagCounter enabledFeatureFlagCounter =
        EnabledFeatureFlagCounter.builder()
            .featureFlagKey(featureFlagKey)
            .maxEnabledCount(maxEnabledCount)
            .build();

    enabledFeatureFlagCounterRepository.save(enabledFeatureFlagCounter);
    EnabledFeatureFlagCounter savedEntity =
        enabledFeatureFlagCounterRepository
            .get(enabledFeatureFlagCounter.getFeatureFlagKey())
            .get();

    assertAll(
        () -> assertNotNull(savedEntity),
        () -> assertNotNull(featureFlagKey, savedEntity.getFeatureFlagKey()),
        () -> assertEquals(maxEnabledCount, savedEntity.getMaxEnabledCount()),
        () -> assertEquals(0L, savedEntity.getCurrentEnabledCount().longValue()));
  }
}
