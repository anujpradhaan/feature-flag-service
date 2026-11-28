package uk.co.gojoko.mosaic.featureflag.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MobileApp {
  private String minimumSupportedVersion;

  public MobileApp minimumSupportedVersion(String minimumSupportedVersion) {
    this.minimumSupportedVersion = minimumSupportedVersion;
    return this;
  }
}
