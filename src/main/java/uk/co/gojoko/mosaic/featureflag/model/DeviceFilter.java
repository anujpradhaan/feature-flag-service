package uk.co.gojoko.mosaic.featureflag.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DeviceFilter {
  private String deviceId;
  private String deviceType;
  private String browser;

  public DeviceFilter deviceId(String deviceId) {
    this.deviceId = deviceId;
    return this;
  }

  public DeviceFilter deviceType(String deviceType) {
    this.deviceType = deviceType;
    return this;
  }

  public DeviceFilter browser(String browser) {
    this.browser = browser;
    return this;
  }
}
