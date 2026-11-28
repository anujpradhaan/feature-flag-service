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
public class Filter {
  private List<Device> devices;
  private Location location;
  private MobileApp mobileApp;

  public Filter devices(List<Device> devices) {
    this.devices = devices;
    return this;
  }

  public Filter location(Location location) {
    this.location = location;
    return this;
  }

  public Filter mobileApp(MobileApp mobileApp) {
    this.mobileApp = mobileApp;
    return this;
  }
}
