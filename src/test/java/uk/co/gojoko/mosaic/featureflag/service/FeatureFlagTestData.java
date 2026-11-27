package uk.co.gojoko.mosaic.featureflag.service;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import uk.co.gojoko.mosaic.featureflag.entity.Device;
import uk.co.gojoko.mosaic.featureflag.entity.FeatureFlag;
import uk.co.gojoko.mosaic.featureflag.entity.Filter;
import uk.co.gojoko.mosaic.featureflag.entity.Location;
import uk.co.gojoko.mosaic.featureflag.entity.MobileApp;
import uk.co.gojoko.mosaic.framework.mosaiccommon.domain.BalanceSheet;
import uk.co.gojoko.mosaic.openapi.feature_flag_service.v0.server.models.DeviceFilter;
import uk.co.gojoko.mosaic.openapi.feature_flag_service.v0.server.models.FeatureType;
import uk.co.gojoko.mosaic.openapi.feature_flag_service.v0.server.models.MobileAppFilter;
import uk.co.gojoko.mosaic.openapi.feature_flag_service.v0.server.models.SearchFilter;

public class FeatureFlagTestData {
  public static DeviceFilter getSearchDeviceFilter(
      String deviceId, String deviceType, String browser) {
    return new DeviceFilter().deviceId(deviceId).browser(browser).deviceType(deviceType);
  }

  public static uk.co.gojoko.mosaic.openapi.feature_flag_service.v0.server.models.FeatureFlag
      getCreateFeatureFlag() {
    return new uk.co.gojoko.mosaic.openapi.feature_flag_service.v0.server.models.FeatureFlag()
        .featureFlagKey(UUID.randomUUID().toString())
        .filter(new uk.co.gojoko.mosaic.openapi.feature_flag_service.v0.server.models.Filter())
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
        .featureType(uk.co.gojoko.mosaic.featureflag.types.FeatureType.TOGGLE)
        .valid(true)
        .build();
  }

  public static SearchFilter getSearchFilter(
      DeviceFilter deviceFilter,
      uk.co.gojoko.mosaic.openapi.feature_flag_service.v0.server.models.BalanceSheet balanceSheet,
      String country,
      MobileAppFilter mobileAppFilter) {
    return new SearchFilter()
        .deviceFilter(deviceFilter)
        .balanceSheet(balanceSheet)
        .country(country)
        .mobileAppFilter(mobileAppFilter);
  }

  public static Filter getFilter(
      Device device,
      Map<BalanceSheet, Boolean> balanceSheetBooleanMap,
      Location location,
      MobileApp mobileApp) {
    return Filter.builder()
        .devices(List.of(device))
        .balanceSheetMap(balanceSheetBooleanMap)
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
