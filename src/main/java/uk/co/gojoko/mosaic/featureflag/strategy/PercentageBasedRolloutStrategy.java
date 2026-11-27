package uk.co.gojoko.mosaic.featureflag.strategy;

import static java.util.Objects.isNull;
import static org.apache.commons.lang3.ObjectUtils.defaultIfNull;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import uk.co.gojoko.mosaic.featureflag.entity.FeatureFlag;
import uk.co.gojoko.mosaic.featureflag.entity.PercentageBasedCounter;
import uk.co.gojoko.mosaic.featureflag.repository.FeatureFlagRepository;
import uk.co.gojoko.mosaic.featureflag.repository.PercentageBasedCounterRepository;
import uk.co.gojoko.mosaic.featureflag.repository.PercentageBasedRolloutRepository;
import uk.co.gojoko.mosaic.featureflag.rules.FilterRuleManager;
import uk.co.gojoko.mosaic.featureflag.types.FeatureType;
import uk.co.gojoko.mosaic.framework.restcommon.exception.ConflictException;
import uk.co.gojoko.mosaic.framework.restcommon.exception.NotFoundException;
import uk.co.gojoko.mosaic.openapi.feature_flag_service.v0.server.models.FeatureFlagCheckRequest;
import uk.co.gojoko.mosaic.openapi.feature_flag_service.v0.server.models.FeatureFlagResponse;

@Service("PERCENTAGE_BASED_ROLLOUT")
@RequiredArgsConstructor
public class PercentageBasedRolloutStrategy implements FeatureStrategy {
  private final FeatureFlagRepository featureFlagRepository;
  private final FilterRuleManager filterRuleManager;
  private final PercentageBasedCounterRepository percentageBasedCounterRepository;
  private final PercentageBasedRolloutRepository percentageBasedRolloutRepository;

  /** 1. Check if feature has expired. 2. Check if feature is even valid. 3. Check if */
  @Override
  public FeatureFlagResponse checkFeature(FeatureFlagCheckRequest featureFlagCheckRequest) {
    String featureFlagKey = featureFlagCheckRequest.getFeatureFlagKey();
    FeatureFlag featureFlagEntity = featureFlagRepository.get(featureFlagKey);
    if (!FeatureType.PERCENTAGE_BASED_ROLLOUT.equals(featureFlagEntity.getFeatureType())) {
      throw new ConflictException("Invalid feature type and key combination", "Conflict");
    }

    var filterDecision = filterRuleManager.execute(featureFlagCheckRequest, featureFlagEntity);
    boolean featureEnabled = false;
    if (filterDecision) {
      var percentageBasedRollout =
          percentageBasedRolloutRepository
              .get(featureFlagKey)
              .orElseThrow(() -> new NotFoundException("Unable fo find feature flag", "NotFound"));

      if (percentageBasedRollout.getPercentageValue() == 0) {
        return new FeatureFlagResponse().enabled(false);
      }

      // if uniqueId present then do hashing
      if (!isNull(featureFlagCheckRequest.getUniqueId())) {
        featureEnabled =
            PercentageBasedRolloutStrategyUtils.shouldEnableFeatureByHashing(
                percentageBasedRollout.getPercentageValue(),
                featureFlagCheckRequest.getUniqueId() + featureFlagKey);
      } else {
        // else fallback on counter method
        var percentageBasedCounter =
            percentageBasedCounterRepository.update(
                PercentageBasedCounter.builder().featureFlagKey(featureFlagKey).build());
        featureEnabled =
            PercentageBasedRolloutStrategyUtils.shouldEnableFeatureByCounter(
                percentageBasedRollout.getPercentageValue(),
                defaultIfNull(percentageBasedCounter.getCounter(), 0L));
      }
    }
    return new FeatureFlagResponse().enabled(featureEnabled);
  }
}
