package uk.co.gojoko.mosaic.featureflag.service;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import uk.co.gojoko.mosaic.featureflag.entity.Device;
import uk.co.gojoko.mosaic.featureflag.entity.FeatureFlag;
import uk.co.gojoko.mosaic.featureflag.entity.Filter;
import uk.co.gojoko.mosaic.featureflag.entity.Location;
import uk.co.gojoko.mosaic.featureflag.entity.MobileApp;
import uk.co.gojoko.mosaic.featureflag.model.DeviceFilter;
import uk.co.gojoko.mosaic.featureflag.model.MobileAppFilter;
import uk.co.gojoko.mosaic.featureflag.model.SearchFilter;
import uk.co.gojoko.mosaic.featureflag.types.FeatureType;

public class FeatureFlagTestData {
  public static DeviceFilter getSearchDeviceFilter(
      String deviceId, String deviceType, String browser) {
    return new DeviceFilter().deviceId(deviceId).browser(browser).deviceType(deviceType);
  }

  public static uk.co.gojoko.mosaic.featureflag.model.FeatureFlag getCreateFeatureFlag() {
    return new uk.co.gojoko.mosaic.featureflag.model.FeatureFlag()
        .featureFlagKey(UUID.randomUUID().toString())
        .filter(new uk.co.gojoko.mosaic.featureflag.model.Filter())
        .valid(true)
        .expiryAt(Instant.parse("2024-06-24T17:42:00Z"))
        .featureType(FeatureType.PERCENTAGE_BASED_ROLLOUT)
        .percentageValue(BigDecimal.valueOf(0.5))
        .defaultDecisionWhenExpired(false)
        .overrideDecision(false)
        .overrideValue(false);
  }

  public static FeatureFlag getFeatureFlag() {
    return FeatureFlag.builder()
        .featureFlagKey("featureFlagKey")
        .featureType(FeatureType.TOGGLE)
        .valid(true)
        .build();
  }

  public static SearchFilter getSearchFilter(
      DeviceFilter deviceFilter, String country, MobileAppFilter mobileAppFilter) {
    return new SearchFilter()
        .deviceFilter(deviceFilter)
        .country(country)
        .mobileAppFilter(mobileAppFilter);
  }

  public static Filter getFilter(Device device, Location location, MobileApp mobileApp) {
    return Filter.builder()
        .devices(List.of(device))
        .location(location)
        .mobileApp(mobileApp)
        .build();
  }

  public static Device getDevice(String deviceType, List<String> deviceIds, List<String> browsers) {
    return Device.builder().deviceType(deviceType).deviceIds(deviceIds).browsers(browsers).build();
  }

  public static Location getLocation(List<String> countries) {
    return Location.builder().countries(countries).build();
  }

  public static MobileApp getMobileApp(String minimumSupportedVersion) {
    return MobileApp.builder().minimumSupportedVersion(minimumSupportedVersion).build();
  }
}
