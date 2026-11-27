package uk.co.gojoko.mosaic.featureflag.strategy;

import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import uk.co.gojoko.mosaic.featureflag.entity.EnabledFeatureFlagCounter;
import uk.co.gojoko.mosaic.featureflag.entity.FeatureFlag;
import uk.co.gojoko.mosaic.featureflag.repository.EnabledFeatureFlagCounterRepository;
import uk.co.gojoko.mosaic.featureflag.repository.FeatureFlagRepository;
import uk.co.gojoko.mosaic.featureflag.rules.FilterRuleManager;
import uk.co.gojoko.mosaic.featureflag.types.FeatureType;
import uk.co.gojoko.mosaic.framework.restcommon.exception.ConflictException;
import uk.co.gojoko.mosaic.openapi.feature_flag_service.v0.server.models.FeatureFlagCheckRequest;
import uk.co.gojoko.mosaic.openapi.feature_flag_service.v0.server.models.FeatureFlagResponse;

@Service("TOGGLE")
@RequiredArgsConstructor
public class FeatureToggleStrategy implements FeatureStrategy {
  private final FeatureFlagRepository featureFlagRepository;
  private final EnabledFeatureFlagCounterRepository enabledFeatureFlagCounterRepository;
  private final FilterRuleManager filterRuleManager;

  /** 1. Check if feature has expired. 2. Check if feature is even valid. 3. Check if */
  @Override
  public FeatureFlagResponse checkFeature(FeatureFlagCheckRequest featureFlagCheckRequest) {
    String featureFlagKey = featureFlagCheckRequest.getFeatureFlagKey();
    FeatureFlag featureFlagEntity = featureFlagRepository.get(featureFlagKey);
    Optional<EnabledFeatureFlagCounter> enabledFeatureFlagCounterEntity =
        enabledFeatureFlagCounterRepository.get(featureFlagKey);

    if (!FeatureType.TOGGLE.equals(featureFlagEntity.getFeatureType())) {
      throw new ConflictException("Invalid feature type and key combination", "Conflict");
    }

    var filterDecision = filterRuleManager.execute(featureFlagCheckRequest, featureFlagEntity);

    if (enabledFeatureFlagCounterEntity.isPresent() && filterDecision) {
      boolean isMaxEnabledCount =
          hasFeatureFlagReachedMaxEnabledCount(enabledFeatureFlagCounterEntity.get());
      if (isMaxEnabledCount) {
        return new FeatureFlagResponse().enabled(false);
      }
      return new FeatureFlagResponse().enabled(true);
    }
    return new FeatureFlagResponse().enabled(filterDecision);
  }

  public boolean hasFeatureFlagReachedMaxEnabledCount(EnabledFeatureFlagCounter entity) {
    int maxEnabledCount = entity.getMaxEnabledCount();
    Long currentRequestCounter = entity.getCurrentEnabledCount();

    if (currentRequestCounter <= maxEnabledCount) {
      entity =
          EnabledFeatureFlagCounter.builder()
              .featureFlagKey(entity.getFeatureFlagKey())
              .maxEnabledCount(maxEnabledCount)
              .build();
      entity =
          enabledFeatureFlagCounterRepository.update(entity); // update() will increment the counter
      currentRequestCounter = entity.getCurrentEnabledCount();
    }
    return currentRequestCounter > maxEnabledCount;
  }
}
