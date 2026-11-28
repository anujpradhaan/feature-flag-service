package uk.co.gojoko.mosaic.featureflag.model;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.time.Instant;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import uk.co.gojoko.mosaic.featureflag.types.FeatureType;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class FeatureFlag {
  @NotBlank private String featureFlagKey;
  private Filter filter;
  @Builder.Default private Boolean valid = true;
  @NotNull private FeatureType featureType;
  private Instant expiryAt;
  private BigDecimal percentageValue;
  private BigDecimal maxEnabledCount;
  @Builder.Default private Boolean defaultDecisionWhenExpired = false;
  @Builder.Default private Boolean overrideDecision = false;
  @Builder.Default private Boolean overrideValue = false;

  public FeatureFlag featureFlagKey(String featureFlagKey) {
    this.featureFlagKey = featureFlagKey;
    return this;
  }

  public FeatureFlag filter(Filter filter) {
    this.filter = filter;
    return this;
  }

  public FeatureFlag valid(Boolean valid) {
    this.valid = valid;
    return this;
  }

  public FeatureFlag featureType(FeatureType featureType) {
    this.featureType = featureType;
    return this;
  }

  public FeatureFlag expiryAt(Instant expiryAt) {
    this.expiryAt = expiryAt;
    return this;
  }

  public FeatureFlag percentageValue(BigDecimal percentageValue) {
    this.percentageValue = percentageValue;
    return this;
  }

  public FeatureFlag maxEnabledCount(BigDecimal maxEnabledCount) {
    this.maxEnabledCount = maxEnabledCount;
    return this;
  }

  public FeatureFlag defaultDecisionWhenExpired(Boolean defaultDecisionWhenExpired) {
    this.defaultDecisionWhenExpired = defaultDecisionWhenExpired;
    return this;
  }

  public FeatureFlag overrideDecision(Boolean overrideDecision) {
    this.overrideDecision = overrideDecision;
    return this;
  }

  public FeatureFlag overrideValue(Boolean overrideValue) {
    this.overrideValue = overrideValue;
    return this;
  }
}
