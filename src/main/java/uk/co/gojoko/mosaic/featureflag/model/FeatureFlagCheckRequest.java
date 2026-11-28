package uk.co.gojoko.mosaic.featureflag.model;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class FeatureFlagCheckRequest {
  @NotBlank private String featureFlagKey;
  private String uniqueId;
  private SearchFilter searchFilter;

  public FeatureFlagCheckRequest featureFlagKey(String featureFlagKey) {
    this.featureFlagKey = featureFlagKey;
    return this;
  }

  public FeatureFlagCheckRequest uniqueId(String uniqueId) {
    this.uniqueId = uniqueId;
    return this;
  }

  public FeatureFlagCheckRequest searchFilter(SearchFilter searchFilter) {
    this.searchFilter = searchFilter;
    return this;
  }
}
