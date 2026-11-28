package uk.co.gojoko.mosaic.featureflag.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class FeatureFlagResponse {
  private Boolean enabled;

  public FeatureFlagResponse enabled(Boolean enabled) {
    this.enabled = enabled;
    return this;
  }
}
