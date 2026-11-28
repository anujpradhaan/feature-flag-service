package uk.co.gojoko.mosaic.featureflag.model;

import java.math.BigDecimal;
import java.time.Instant;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UpdateFeatureFlagRequest {
  private Filter filter;
  private Boolean valid;
  private Instant expiryAt;
  private BigDecimal percentageValue;
  private BigDecimal maxEnabledCount;
  private Boolean defaultDecisionWhenExpired;
  private Boolean overrideDecision;
  private Boolean overrideValue;

  public UpdateFeatureFlagRequest filter(Filter filter) {
    this.filter = filter;
    return this;
  }

  public UpdateFeatureFlagRequest valid(Boolean valid) {
    this.valid = valid;
    return this;
  }

  public UpdateFeatureFlagRequest expiryAt(Instant expiryAt) {
    this.expiryAt = expiryAt;
    return this;
  }

  public UpdateFeatureFlagRequest percentageValue(BigDecimal percentageValue) {
    this.percentageValue = percentageValue;
    return this;
  }

  public UpdateFeatureFlagRequest maxEnabledCount(BigDecimal maxEnabledCount) {
    this.maxEnabledCount = maxEnabledCount;
    return this;
  }

  public UpdateFeatureFlagRequest defaultDecisionWhenExpired(Boolean defaultDecisionWhenExpired) {
    this.defaultDecisionWhenExpired = defaultDecisionWhenExpired;
    return this;
  }

  public UpdateFeatureFlagRequest overrideDecision(Boolean overrideDecision) {
    this.overrideDecision = overrideDecision;
    return this;
  }

  public UpdateFeatureFlagRequest overrideValue(Boolean overrideValue) {
    this.overrideValue = overrideValue;
    return this;
  }
}
