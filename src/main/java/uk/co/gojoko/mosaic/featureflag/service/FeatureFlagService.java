package uk.co.gojoko.mosaic.featureflag.service;

import static java.util.Objects.isNull;
import static java.util.Objects.nonNull;
import static org.apache.commons.lang3.ObjectUtils.defaultIfNull;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Map;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.stereotype.Service;
import uk.co.gojoko.mosaic.featureflag.entity.EnabledFeatureFlagCounter;
import uk.co.gojoko.mosaic.featureflag.entity.FeatureFlag;
import uk.co.gojoko.mosaic.featureflag.entity.PercentageBasedRollout;
import uk.co.gojoko.mosaic.featureflag.mapper.FeatureFlagRequestMapper;
import uk.co.gojoko.mosaic.featureflag.mapper.FilterMapper;
import uk.co.gojoko.mosaic.featureflag.repository.EnabledFeatureFlagCounterRepository;
import uk.co.gojoko.mosaic.featureflag.repository.FeatureFlagRepository;
import uk.co.gojoko.mosaic.featureflag.repository.PercentageBasedCounterRepository;
import uk.co.gojoko.mosaic.featureflag.repository.PercentageBasedRolloutRepository;
import uk.co.gojoko.mosaic.featureflag.strategy.FeatureStrategy;
import uk.co.gojoko.mosaic.framework.restcommon.exception.BadRequestException;
import uk.co.gojoko.mosaic.framework.restcommon.exception.NotFoundException;
import uk.co.gojoko.mosaic.openapi.feature_flag_service.v0.server.models.FeatureFlagCheckRequest;
import uk.co.gojoko.mosaic.openapi.feature_flag_service.v0.server.models.FeatureFlagResponse;
import uk.co.gojoko.mosaic.openapi.feature_flag_service.v0.server.models.FeatureType;
import uk.co.gojoko.mosaic.openapi.feature_flag_service.v0.server.models.UpdateFeatureFlagRequest;

@Service
@RequiredArgsConstructor
@Log4j2
public class FeatureFlagService {
  private final FeatureFlagRepository featureFlagRepository;
  private final PercentageBasedRolloutRepository percentageBasedRolloutRepository;
  private final PercentageBasedCounterRepository percentageBasedCounterRepository;
  private final EnabledFeatureFlagCounterRepository enabledFeatureFlagCounterRepository;
  private final FeatureFlagRequestMapper featureFlagRequestMapper;
  private final FilterMapper filterMapper;
  private final Map<String, FeatureStrategy> featureStrategyMap;

  public uk.co.gojoko.mosaic.openapi.feature_flag_service.v0.server.models.FeatureFlag
      createFeatureFlag(
          uk.co.gojoko.mosaic.openapi.feature_flag_service.v0.server.models.FeatureFlag
              createFeatureFlag) {

    if (!isNull(featureFlagRepository.get(createFeatureFlag.getFeatureFlagKey()))) {
      throw new BadRequestException(
          "Feature flag with key " + createFeatureFlag.getFeatureFlagKey() + " already exists",
          "400");
    }
    int maxEnabledCount = defaultIfNull(createFeatureFlag.getMaxEnabledCount(), 0).intValue();

    log.info("Creating a feature flag with data : {}", createFeatureFlag);

    if (createFeatureFlag.getFeatureType().equals(FeatureType.PERCENTAGE_BASED_ROLLOUT)) {
      if (isNull(createFeatureFlag.getPercentageValue())) {
        throw new BadRequestException(
            "PercentageValue cannot be null if featureType is PERCENTAGE_BASED_ROLLOUT");
      }
      if (!isBetween(createFeatureFlag.getPercentageValue(), 0, 1)) {
        throw new BadRequestException("Percentage value must be between 0.0 and 1.0");
      }
      if (maxEnabledCount > 0 || maxEnabledCount < 0) {
        throw new BadRequestException(
            "maxEnabledCount cannot be greater or less than 0 for feature flags of type, "
                + FeatureType.PERCENTAGE_BASED_ROLLOUT);
      }
      var percentageBasedRollout =
          featureFlagRequestMapper.mapToPercentageBasedRolloutEntity(createFeatureFlag);
      percentageBasedRolloutRepository.save(percentageBasedRollout);
    } else if (createFeatureFlag.getFeatureType().equals(FeatureType.TOGGLE)) {
      if (maxEnabledCount > 0) {
        EnabledFeatureFlagCounter enabledFeatureFlagCounter =
            featureFlagRequestMapper.enabledFeatureFlagCounter(createFeatureFlag);
        enabledFeatureFlagCounterRepository.save(enabledFeatureFlagCounter);
      } else if (maxEnabledCount < 0) {
        throw new BadRequestException("maxEnabledCount must be greater or equal to 0.");
      }
    }

    var featureFlag = featureFlagRequestMapper.mapToEntity(createFeatureFlag);
    featureFlagRepository.save(featureFlag);
    return createFeatureFlag;
  }

  public FeatureFlagResponse getFeatureFlagResponse(
      FeatureFlagCheckRequest featureFlagCheckRequest) {
    // find the feature flag.
    var featureFlag = featureFlagRepository.get(featureFlagCheckRequest.getFeatureFlagKey());

    if (isNull(featureFlag)) {
      return new FeatureFlagResponse().enabled(false);
    }

    // If the feature flag value has been overridden then use the override value to get the decision
    // without matching any filters
    if (featureFlag.isOverrideDecision()) {
      return new FeatureFlagResponse().enabled(featureFlag.isOverrideValue());
    }

    if (!featureFlag.isValid()) {
      return new FeatureFlagResponse().enabled(false);
    }

    // Feature expired, then
    if (nonNull(featureFlag.getExpiryAt()) && featureFlag.getExpiryAt().isBefore(Instant.now())) {
      return new FeatureFlagResponse().enabled(featureFlag.isDefaultDecisionWhenExpired());
    }
    // find the strategy
    return featureStrategyMap
        .get(featureFlag.getFeatureType().name())
        .checkFeature(featureFlagCheckRequest);
  }

  public FeatureFlag updateFeatureFlag(
      String featureFlagKey, UpdateFeatureFlagRequest updateFeatureFlagRequest) {
    var featureFlag = getFeatureFlag(featureFlagKey);

    updateEnabledFeatureFlagCounter(featureFlag, updateFeatureFlagRequest);
    updatePercentageBasedRollout(featureFlag, updateFeatureFlagRequest);

    var patchedFeatureFlag = patchFeatureFlag(featureFlag, updateFeatureFlagRequest);
    featureFlagRepository.save(patchedFeatureFlag);

    return patchedFeatureFlag;
  }

  public void deleteFeatureFlag(String featureFlagKey) {
    var featureFlag = getFeatureFlag(featureFlagKey);
    featureFlagRepository.delete(featureFlag);
    if (uk.co.gojoko.mosaic.featureflag.types.FeatureType.PERCENTAGE_BASED_ROLLOUT
        == featureFlag.getFeatureType()) {
      percentageBasedCounterRepository.delete(featureFlagKey);
      percentageBasedRolloutRepository.delete(featureFlagKey);
    }
    Optional<EnabledFeatureFlagCounter> enabledFeatureFlagCounter =
        enabledFeatureFlagCounterRepository.get(featureFlagKey);
    enabledFeatureFlagCounter.ifPresent(enabledFeatureFlagCounterRepository::delete);
  }

  private void updateEnabledFeatureFlagCounter(
      FeatureFlag featureFlag, UpdateFeatureFlagRequest updateFeatureFlagRequest) {
    int newMaxEnabledCount =
        defaultIfNull(updateFeatureFlagRequest.getMaxEnabledCount(), 0).intValue();

    Optional<EnabledFeatureFlagCounter> enabledFeatureFlagCounter =
        enabledFeatureFlagCounterRepository.get(featureFlag.getFeatureFlagKey());

    if (newMaxEnabledCount > 0 && enabledFeatureFlagCounter.isPresent()) {
      EnabledFeatureFlagCounter entity = enabledFeatureFlagCounter.get();
      int currentEnabledCount = Math.toIntExact(entity.getCurrentEnabledCount());
      if (newMaxEnabledCount <= currentEnabledCount) {
        throw new BadRequestException(
            "the new max Requests cannot be less than or equal to the current request counter value"
                + " which is, "
                + currentEnabledCount);
      }
      entity.setMaxEnabledCount(newMaxEnabledCount);
      enabledFeatureFlagCounterRepository.update(entity);
    } else if (newMaxEnabledCount > 0) {
      enabledFeatureFlagCounterRepository.save(
          EnabledFeatureFlagCounter.builder()
              .featureFlagKey(featureFlag.getFeatureFlagKey())
              .currentEnabledCount(Long.valueOf(0))
              .maxEnabledCount(updateFeatureFlagRequest.getMaxEnabledCount().intValue())
              .build());
    }
  }

  private void updatePercentageBasedRollout(
      FeatureFlag featureFlag, UpdateFeatureFlagRequest updateFeatureFlagRequest) {
    if (!isNull(updateFeatureFlagRequest.getPercentageValue())) {
      if (featureFlag.getFeatureType()
          != uk.co.gojoko.mosaic.featureflag.types.FeatureType.PERCENTAGE_BASED_ROLLOUT) {
        throw new BadRequestException(
            "Cannot update percentage value for non PERCENTAGE_BASED_ROLLOUT feature flags");
      }
      percentageBasedRolloutRepository.save(
          PercentageBasedRollout.builder()
              .featureFlagKey(featureFlag.getFeatureFlagKey())
              .percentageValue(updateFeatureFlagRequest.getPercentageValue().doubleValue())
              .build());
    }
  }

  private FeatureFlag patchFeatureFlag(
      FeatureFlag featureFlag, UpdateFeatureFlagRequest updateFeatureFlagRequest) {
    if (!isNull(updateFeatureFlagRequest.getFilter()))
      featureFlag.setFilter(filterMapper.mapFilter(updateFeatureFlagRequest.getFilter()));

    if (!isNull(updateFeatureFlagRequest.getExpiryAt()))
      featureFlag.setExpiryAt(updateFeatureFlagRequest.getExpiryAt());

    if (!isNull(updateFeatureFlagRequest.getDefaultDecisionWhenExpired()))
      featureFlag.setDefaultDecisionWhenExpired(
          updateFeatureFlagRequest.getDefaultDecisionWhenExpired());

    if (!isNull(updateFeatureFlagRequest.getOverrideDecision()))
      featureFlag.setOverrideDecision(updateFeatureFlagRequest.getOverrideDecision());

    if (!isNull(updateFeatureFlagRequest.getOverrideValue()))
      featureFlag.setOverrideValue(updateFeatureFlagRequest.getOverrideValue());

    if (!isNull(updateFeatureFlagRequest.getValid()))
      featureFlag.setValid(updateFeatureFlagRequest.getValid());

    return featureFlag;
  }

  private FeatureFlag getFeatureFlag(String featureFlagKey) {
    var featureFlag = featureFlagRepository.get(featureFlagKey);

    if (isNull(featureFlag)) {
      throw new NotFoundException(
          "Feature flag with featureFlagKey=%s does not exist".formatted(featureFlagKey));
    }
    return featureFlag;
  }

  public uk.co.gojoko.mosaic.openapi.feature_flag_service.v0.server.models.FeatureFlag
      getFeatureFlagDetails(String featureFlagKey) {
    var featureFlag = featureFlagRepository.get(featureFlagKey);
    var featureFlagResponse = featureFlagRequestMapper.mapToApiModel(featureFlag);

    var enabledFeatureFlagCounter = enabledFeatureFlagCounterRepository.get(featureFlagKey);
    var percentageBasedRollout = percentageBasedRolloutRepository.get(featureFlagKey);
    featureFlagResponse.setPercentageValue(
        percentageBasedRollout
            .map(basedRollout -> BigDecimal.valueOf(basedRollout.getPercentageValue()))
            .orElse(null));
    featureFlagResponse.setMaxEnabledCount(
        enabledFeatureFlagCounter
            .map(enabledCounter -> BigDecimal.valueOf(enabledCounter.getMaxEnabledCount()))
            .orElse(null));

    if (isNull(featureFlag)) {
      throw new NotFoundException(
          "Feature flag with featureFlagKey=%s does not exist".formatted(featureFlagKey));
    }

    return featureFlagResponse;
  }

  private boolean isBetween(BigDecimal value, double lowerBound, double upperBound) {
    return value.compareTo(BigDecimal.valueOf(lowerBound)) >= 0
        && value.compareTo(BigDecimal.valueOf(upperBound)) <= 0;
  }
}
