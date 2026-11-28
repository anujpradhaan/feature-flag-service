package uk.co.gojoko.mosaic.featureflag.model;

import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Device {
  private String deviceType;
  private List<String> browsers;
  private List<String> deviceIds;

  public Device deviceType(String deviceType) {
    this.deviceType = deviceType;
    return this;
  }

  public Device browsers(List<String> browsers) {
    this.browsers = browsers;
    return this;
  }

  public Device deviceIds(List<String> deviceIds) {
    this.deviceIds = deviceIds;
    return this;
  }
}
