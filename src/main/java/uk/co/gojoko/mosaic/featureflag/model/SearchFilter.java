package uk.co.gojoko.mosaic.featureflag.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SearchFilter {
  private String country;
  private DeviceFilter deviceFilter;
  private MobileAppFilter mobileAppFilter;

  public SearchFilter country(String country) {
    this.country = country;
    return this;
  }

  public SearchFilter deviceFilter(DeviceFilter deviceFilter) {
    this.deviceFilter = deviceFilter;
    return this;
  }

  public SearchFilter mobileAppFilter(MobileAppFilter mobileAppFilter) {
    this.mobileAppFilter = mobileAppFilter;
    return this;
  }
}
