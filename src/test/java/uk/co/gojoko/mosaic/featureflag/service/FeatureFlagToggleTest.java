package uk.co.gojoko.mosaic.featureflag.service;

import static java.util.Objects.isNull;
import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import java.util.List;
import java.util.UUID;
import java.util.stream.Stream;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.springframework.beans.factory.annotation.Autowired;
import uk.co.gojoko.mosaic.featureflag.IntegrationTest;
import uk.co.gojoko.mosaic.featureflag.entity.Device;
import uk.co.gojoko.mosaic.featureflag.entity.EnabledFeatureFlagCounter;
import uk.co.gojoko.mosaic.featureflag.entity.FeatureFlag;
import uk.co.gojoko.mosaic.featureflag.entity.Filter;
import uk.co.gojoko.mosaic.featureflag.repository.EnabledFeatureFlagCounterRepository;
import uk.co.gojoko.mosaic.featureflag.repository.FeatureFlagRepository;
import uk.co.gojoko.mosaic.featureflag.types.FeatureType;
import uk.co.gojoko.mosaic.openapi.feature_flag_service.v0.server.models.DeviceFilter;
import uk.co.gojoko.mosaic.openapi.feature_flag_service.v0.server.models.FeatureFlagCheckRequest;
import uk.co.gojoko.mosaic.openapi.feature_flag_service.v0.server.models.FeatureFlagResponse;
import uk.co.gojoko.mosaic.openapi.feature_flag_service.v0.server.models.SearchFilter;

public class FeatureFlagToggleTest extends IntegrationTest {

  @Autowired private FeatureFlagService featureFlagService;

  @Autowired private FeatureFlagRepository featureFlagRepository;
  @Autowired private EnabledFeatureFlagCounterRepository enabledFeatureFlagCounterRepository;

  @Disabled
  @ParameterizedTest(name = "{0}")
  @MethodSource("testScenariosForToggleFeatureFlag")
  @DisplayName("Feature toggle with search filters")
  void featureToggleTestsWhenSearchFilterProvided(
      String scenarioName,
      String featureFlagKey,
      String searchKey,
      Filter definitionFilter,
      SearchFilter searchFilter,
      boolean expected) {

    var featureFlag =
        FeatureFlag.builder()
            .featureFlagKey(featureFlagKey)
            .featureType(FeatureType.TOGGLE)
            .filter(definitionFilter)
            .build();
    featureFlagRepository.save(featureFlag);

    var checkRequest =
        new FeatureFlagCheckRequest().featureFlagKey(searchKey).searchFilter(searchFilter);

    var response = featureFlagService.getFeatureFlagResponse(checkRequest);
    assertAll(() -> assertNotNull(response), () -> assertEquals(expected, response.getEnabled()));
  }

  @ParameterizedTest(name = "{1}")
  @MethodSource("testScenariosForToggleFeatureFlagWhenEnabledFeatureFlagCounterGiven")
  @DisplayName("Feature toggle when an EnableFeatureFlagCounter is given")
  void featureToggleTestsWhenEnabledFeatureFlagCounterGiven(
      String featureFlagKey,
      int maxEnabledCount,
      int expectedCurrentEnabledCount,
      boolean expectedValid) {

    var featureFlag =
        FeatureFlag.builder()
            .featureFlagKey(featureFlagKey)
            .featureType(FeatureType.TOGGLE)
            .filter(null)
            .build();
    featureFlagRepository.save(featureFlag);

    FeatureFlagResponse featureFlagResponse = null;

    EnabledFeatureFlagCounter newEnabledFeatureFlagCounter =
        EnabledFeatureFlagCounter.builder()
            .featureFlagKey(featureFlagKey)
            .maxEnabledCount(maxEnabledCount)
            .build();

    enabledFeatureFlagCounterRepository.save(newEnabledFeatureFlagCounter);
    int iterations = expectedCurrentEnabledCount;

    for (int i = 0; i < iterations; i++) {
      FeatureFlagCheckRequest featureFlagCheckRequest =
          new FeatureFlagCheckRequest().featureFlagKey(featureFlagKey);
      featureFlagResponse = featureFlagService.getFeatureFlagResponse(featureFlagCheckRequest);
    }
    EnabledFeatureFlagCounter enabledFeatureFlagCounter =
        enabledFeatureFlagCounterRepository.get(featureFlagKey).get();
    boolean actualIsFeatureFlagEnabled =
        !isNull(featureFlagResponse) && featureFlagResponse.getEnabled();

    assertAll(
        () ->
            assertEquals(
                expectedCurrentEnabledCount,
                enabledFeatureFlagCounter.getCurrentEnabledCount(),
                "currentEnabledCount is: "
                    + enabledFeatureFlagCounter.getCurrentEnabledCount()
                    + ", but should be "
                    + expectedCurrentEnabledCount),
        () ->
            assertEquals(
                expectedValid,
                actualIsFeatureFlagEnabled,
                "actualIsFeatureFlagEnabled is: "
                    + actualIsFeatureFlagEnabled
                    + ", but should be "
                    + expectedValid));
  }

  static Stream<Arguments> testScenariosForToggleFeatureFlagWhenEnabledFeatureFlagCounterGiven() {
    return Stream.of(
        Arguments.of("reachedMaxEnabledCount", 10, 10, true),
        Arguments.of("aboveMaxEnabledCount", 10, 11, false),
        Arguments.of("lessThanMaxEnabledCount", 10, 5, true),
        Arguments.of("noRequestsMade", 10, 1, true));
  }

  public static Stream<Arguments> testScenariosForToggleFeatureFlag() {
    var featureFlagKey = UUID.randomUUID().toString();
    var deviceId1 = UUID.randomUUID().toString();
    var deviceId2 = UUID.randomUUID().toString();
    var deviceType = "ios";
    var device = Device.builder().deviceType(deviceType).deviceIds(List.of(deviceId1)).build();
    var filter = Filter.builder().devices(List.of(device)).build();

    var searchFilterForEnabled =
        new SearchFilter()
            .deviceFilter(new DeviceFilter().deviceId(deviceId1).deviceType(deviceType));

    var searchFilterForDisabledWithoutDeviceType =
        new SearchFilter().deviceFilter(new DeviceFilter().deviceId(deviceId1));

    var searchFilterForDisabled =
        new SearchFilter()
            .deviceFilter(new DeviceFilter().deviceId(deviceId2).deviceType(deviceType));

    return Stream.of(
        Arguments.of(
            "Enabled for same feature flag key and no filter",
            featureFlagKey,
            featureFlagKey,
            null,
            null,
            true,
            false),
        Arguments.of(
            "Disabled for different feature flag key and no filter",
            featureFlagKey,
            UUID.randomUUID().toString(),
            null,
            null,
            false,
            false),
        Arguments.of(
            "Enabled for same device id",
            featureFlagKey,
            featureFlagKey,
            filter,
            searchFilterForEnabled,
            true,
            false),
        Arguments.of(
            "Disabled for same device id but no device type",
            featureFlagKey,
            featureFlagKey,
            filter,
            searchFilterForDisabledWithoutDeviceType,
            false,
            false),
        Arguments.of(
            "Disabled for different device id",
            featureFlagKey,
            featureFlagKey,
            filter,
            searchFilterForDisabled,
            false,
            false));
  }
}
