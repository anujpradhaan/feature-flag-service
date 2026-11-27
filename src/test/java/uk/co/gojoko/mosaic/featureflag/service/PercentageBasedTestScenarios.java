package uk.co.gojoko.mosaic.featureflag.service;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Stream;
import org.jetbrains.annotations.NotNull;
import org.junit.jupiter.params.provider.Arguments;
import uk.co.gojoko.mosaic.featureflag.entity.Filter;
import uk.co.gojoko.mosaic.framework.mosaiccommon.domain.BalanceSheet;
import uk.co.gojoko.mosaic.openapi.feature_flag_service.v0.server.models.MobileAppFilter;
import uk.co.gojoko.mosaic.openapi.feature_flag_service.v0.server.models.SearchFilter;

class PercentageBasedTestScenarios {

  static class PositiveScenarios {
    static Stream<Arguments> getNoFilterTestScenarios() {
      var featureFlagKeys =
          List.of(
              UUID.randomUUID().toString(),
              UUID.randomUUID().toString(),
              UUID.randomUUID().toString(),
              UUID.randomUUID().toString(),
              UUID.randomUUID().toString(),
              UUID.randomUUID().toString());
      return createPositiveTestScenarios(featureFlagKeys, null, null, "no filter");
    }

    static Stream<Arguments> getDeviceIdFilterTestScenarios() {
      var deviceId = UUID.randomUUID().toString();
      var device = FeatureFlagTestData.getDevice(null, List.of(deviceId), null);
      var deviceIdFilter = FeatureFlagTestData.getFilter(device, null, null, null);

      var searchDeviceFilter = FeatureFlagTestData.getSearchDeviceFilter(deviceId, null, null);
      var searchFilterWithDevice =
          FeatureFlagTestData.getSearchFilter(searchDeviceFilter, null, null, null);

      var featureFlagKeys =
          List.of(
              UUID.randomUUID().toString(),
              UUID.randomUUID().toString(),
              UUID.randomUUID().toString(),
              UUID.randomUUID().toString(),
              UUID.randomUUID().toString(),
              UUID.randomUUID().toString());
      return createPositiveTestScenarios(
          featureFlagKeys, deviceIdFilter, searchFilterWithDevice, "just device id filter");
    }

    static Stream<Arguments> getTestScenariosForDeviceId_Type_And_Browser() {
      var deviceId = UUID.randomUUID().toString();
      var deviceType = "android";
      var browser = "chrome";
      var device = FeatureFlagTestData.getDevice(deviceType, List.of(deviceId), List.of(browser));
      var deviceIdFilter = FeatureFlagTestData.getFilter(device, null, null, null);

      var searchDeviceFilter =
          FeatureFlagTestData.getSearchDeviceFilter(deviceId, deviceType, browser);
      var searchFilterWithDevice =
          FeatureFlagTestData.getSearchFilter(searchDeviceFilter, null, null, null);

      var featureFlagKeys =
          List.of(
              UUID.randomUUID().toString(),
              UUID.randomUUID().toString(),
              UUID.randomUUID().toString(),
              UUID.randomUUID().toString(),
              UUID.randomUUID().toString(),
              UUID.randomUUID().toString());
      return createPositiveTestScenarios(
          featureFlagKeys,
          deviceIdFilter,
          searchFilterWithDevice,
          "device id, type and browser filter");
    }

    static Stream<Arguments> getTestScenariosForDeviceLocationAndApp() {
      var deviceId = UUID.randomUUID().toString();
      var deviceType = "android";
      var browser = "chrome";

      var device = FeatureFlagTestData.getDevice(deviceType, List.of(deviceId), List.of(browser));
      var location = FeatureFlagTestData.getLocation(List.of("UK", "USA", "INDIA"));
      var mobileApp = FeatureFlagTestData.getMobileApp("1.2.1");
      var deviceIdFilter =
          FeatureFlagTestData.getFilter(
              device, Map.of(BalanceSheet.A_0013, Boolean.TRUE), location, mobileApp);

      var searchFilterWithDevice = FeatureFlagTestData.getSearchFilter(null, null, null, null);

      var featureFlagKeys =
          List.of(
              UUID.randomUUID().toString(),
              UUID.randomUUID().toString(),
              UUID.randomUUID().toString(),
              UUID.randomUUID().toString(),
              UUID.randomUUID().toString(),
              UUID.randomUUID().toString());
      return createPositiveTestScenarios(
          featureFlagKeys, deviceIdFilter, searchFilterWithDevice, "device id, type and browser");
    }
  }

  static class NegativeScenarios {

    static Stream<Arguments> testScenariosForDifferentDeviceId() {
      var deviceId = UUID.randomUUID().toString();
      var device = FeatureFlagTestData.getDevice(null, List.of(deviceId), null);
      var deviceIdFilter = FeatureFlagTestData.getFilter(device, null, null, null);

      var searchedDeviceId = UUID.randomUUID().toString();
      var searchDeviceFilter =
          FeatureFlagTestData.getSearchDeviceFilter(searchedDeviceId, null, null);
      var searchFilterWithDevice =
          FeatureFlagTestData.getSearchFilter(searchDeviceFilter, null, null, null);

      var featureFlagKeys =
          List.of(
              UUID.randomUUID().toString(),
              UUID.randomUUID().toString(),
              UUID.randomUUID().toString(),
              UUID.randomUUID().toString(),
              UUID.randomUUID().toString(),
              UUID.randomUUID().toString());
      return createNegativeTestScenarios(
          featureFlagKeys, deviceIdFilter, searchFilterWithDevice, "Different device id");
    }

    static Stream<Arguments> testScenariosForSameDeviceIdAndTypeButDifferentBrowser() {
      var deviceId = UUID.randomUUID().toString();
      var deviceType = "android";
      var browser = "chrome";
      var device = FeatureFlagTestData.getDevice(deviceType, List.of(deviceId), List.of(browser));
      var deviceIdFilter = FeatureFlagTestData.getFilter(device, null, null, null);

      var searchDeviceFilter =
          FeatureFlagTestData.getSearchDeviceFilter(deviceId, deviceType, "mozilla");
      var searchFilterWithDevice =
          FeatureFlagTestData.getSearchFilter(searchDeviceFilter, null, null, null);

      var featureFlagKeys =
          List.of(
              UUID.randomUUID().toString(),
              UUID.randomUUID().toString(),
              UUID.randomUUID().toString(),
              UUID.randomUUID().toString(),
              UUID.randomUUID().toString(),
              UUID.randomUUID().toString());
      return createNegativeTestScenarios(
          featureFlagKeys, deviceIdFilter, searchFilterWithDevice, "Different browser");
    }

    static Stream<Arguments> getTestScenariosForDifferentLocation() {
      var deviceId = UUID.randomUUID().toString();
      var deviceType = "android";
      var browser = "chrome";

      var device = FeatureFlagTestData.getDevice(deviceType, List.of(deviceId), List.of(browser));
      var location = FeatureFlagTestData.getLocation(List.of("UK", "USA", "INDIA"));
      var mobileApp = FeatureFlagTestData.getMobileApp("1.2.1");
      var deviceIdFilter =
          FeatureFlagTestData.getFilter(
              device, Map.of(BalanceSheet.A_0013, Boolean.TRUE), location, mobileApp);

      var searchDeviceFilter =
          FeatureFlagTestData.getSearchDeviceFilter(deviceId, deviceType, browser);
      var searchFilterWithDevice =
          FeatureFlagTestData.getSearchFilter(searchDeviceFilter, null, "GERMANY", null);

      var featureFlagKeys =
          List.of(
              UUID.randomUUID().toString(),
              UUID.randomUUID().toString(),
              UUID.randomUUID().toString(),
              UUID.randomUUID().toString(),
              UUID.randomUUID().toString(),
              UUID.randomUUID().toString());
      return createNegativeTestScenarios(
          featureFlagKeys, deviceIdFilter, searchFilterWithDevice, "Different Location");
    }

    static Stream<Arguments> getTestScenariosForDifferentBalanceSheet() {
      var deviceId = UUID.randomUUID().toString();
      var deviceType = "android";
      var browser = "chrome";

      var device = FeatureFlagTestData.getDevice(deviceType, List.of(deviceId), List.of(browser));
      var location = FeatureFlagTestData.getLocation(List.of("UK", "USA", "INDIA"));
      var mobileApp = FeatureFlagTestData.getMobileApp("1.2.1");
      var filter =
          FeatureFlagTestData.getFilter(
              device, Map.of(BalanceSheet.A_0013, Boolean.TRUE), location, mobileApp);

      var searchFilterWithDevice =
          FeatureFlagTestData.getSearchFilter(
              null,
              uk.co.gojoko.mosaic.openapi.feature_flag_service.v0.server.models.BalanceSheet
                  .BS_0001,
              null,
              null);

      var featureFlagKeys =
          List.of(
              UUID.randomUUID().toString(),
              UUID.randomUUID().toString(),
              UUID.randomUUID().toString(),
              UUID.randomUUID().toString(),
              UUID.randomUUID().toString(),
              UUID.randomUUID().toString());
      return createNegativeTestScenarios(
          featureFlagKeys, filter, searchFilterWithDevice, "Different Balance Sheet");
    }

    static Stream<Arguments> getTestScenariosFoUnSupportedAppVersion() {
      var deviceId = UUID.randomUUID().toString();
      var deviceType = "android";
      var browser = "chrome";

      var device = FeatureFlagTestData.getDevice(deviceType, List.of(deviceId), List.of(browser));
      var location = FeatureFlagTestData.getLocation(List.of("UK", "USA", "INDIA"));
      var mobileApp = FeatureFlagTestData.getMobileApp("1.2.1");
      var filter =
          FeatureFlagTestData.getFilter(
              device, Map.of(BalanceSheet.A_0013, Boolean.TRUE), location, mobileApp);

      var mobileAppFilter = new MobileAppFilter().appVersion("1.0.0");

      var searchFilterWithDevice =
          FeatureFlagTestData.getSearchFilter(null, null, null, mobileAppFilter);

      var featureFlagKeys =
          List.of(
              UUID.randomUUID().toString(),
              UUID.randomUUID().toString(),
              UUID.randomUUID().toString(),
              UUID.randomUUID().toString(),
              UUID.randomUUID().toString(),
              UUID.randomUUID().toString());
      return createNegativeTestScenarios(
          featureFlagKeys, filter, searchFilterWithDevice, "Unsupported app version");
    }
  }

  @NotNull
  private static Stream<Arguments> createPositiveTestScenarios(
      List<String> featureFlagKeys,
      Filter deviceIdFilter,
      SearchFilter searchFilterWithDevice,
      String scenarioSuffix) {
    return Stream.of(
        getArgument(
            featureFlagKeys.get(0), deviceIdFilter, searchFilterWithDevice, 0.0, 0, scenarioSuffix),
        getArgument(
            featureFlagKeys.get(1),
            deviceIdFilter,
            searchFilterWithDevice,
            0.01,
            1,
            scenarioSuffix),
        getArgument(
            featureFlagKeys.get(2),
            deviceIdFilter,
            searchFilterWithDevice,
            0.05,
            5,
            scenarioSuffix),
        getArgument(
            featureFlagKeys.get(3),
            deviceIdFilter,
            searchFilterWithDevice,
            0.5,
            50,
            scenarioSuffix),
        getArgument(
            featureFlagKeys.get(4),
            deviceIdFilter,
            searchFilterWithDevice,
            0.89,
            89,
            scenarioSuffix),
        getArgument(
            featureFlagKeys.get(5),
            deviceIdFilter,
            searchFilterWithDevice,
            1.0,
            100,
            scenarioSuffix));
  }

  @NotNull
  private static Stream<Arguments> createNegativeTestScenarios(
      List<String> featureFlagKeys,
      Filter deviceIdFilter,
      SearchFilter searchFilterWithDevice,
      String scenarioSuffix) {
    return Stream.of(
        getArgument(
            featureFlagKeys.get(0), deviceIdFilter, searchFilterWithDevice, 0.0, 0, scenarioSuffix),
        getArgument(
            featureFlagKeys.get(1),
            deviceIdFilter,
            searchFilterWithDevice,
            0.01,
            0,
            scenarioSuffix),
        getArgument(
            featureFlagKeys.get(2),
            deviceIdFilter,
            searchFilterWithDevice,
            0.05,
            0,
            scenarioSuffix),
        getArgument(
            featureFlagKeys.get(3), deviceIdFilter, searchFilterWithDevice, 0.5, 0, scenarioSuffix),
        getArgument(
            featureFlagKeys.get(4),
            deviceIdFilter,
            searchFilterWithDevice,
            0.89,
            0,
            scenarioSuffix),
        getArgument(
            featureFlagKeys.get(5),
            deviceIdFilter,
            searchFilterWithDevice,
            1.0,
            0,
            scenarioSuffix));
  }

  @NotNull
  private static Arguments getArgument(
      String featureFlagKey,
      Filter deviceIdFilter,
      SearchFilter searchFilterWithDevice,
      double percentageValue,
      int expectedNumberOfEnabledCount,
      String scenariosPrefix) {
    return Arguments.of(
        "%s : Expect %d out of 100".formatted(scenariosPrefix, expectedNumberOfEnabledCount),
        featureFlagKey,
        percentageValue, // enabled for %
        100,
        expectedNumberOfEnabledCount, // expected the enabled flag these many times
        featureFlagKey,
        deviceIdFilter,
        searchFilterWithDevice);
  }
}
