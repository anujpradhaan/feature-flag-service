package uk.co.gojoko.mosaic.featureflag.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MobileAppFilter {
  private String appVersion;

  public MobileAppFilter appVersion(String appVersion) {
    this.appVersion = appVersion;
    return this;
  }
}
