package uk.co.gojoko.mosaic.featureflag.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static uk.co.gojoko.mosaic.featureflag.service.PercentageBasedTestScenarios.NegativeScenarios.getTestScenariosFoUnSupportedAppVersion;
import static uk.co.gojoko.mosaic.featureflag.service.PercentageBasedTestScenarios.NegativeScenarios.getTestScenariosForDifferentBalanceSheet;
import static uk.co.gojoko.mosaic.featureflag.service.PercentageBasedTestScenarios.NegativeScenarios.getTestScenariosForDifferentLocation;
import static uk.co.gojoko.mosaic.featureflag.service.PercentageBasedTestScenarios.NegativeScenarios.testScenariosForDifferentDeviceId;
import static uk.co.gojoko.mosaic.featureflag.service.PercentageBasedTestScenarios.NegativeScenarios.testScenariosForSameDeviceIdAndTypeButDifferentBrowser;
import static uk.co.gojoko.mosaic.featureflag.service.PercentageBasedTestScenarios.PositiveScenarios.getDeviceIdFilterTestScenarios;
import static uk.co.gojoko.mosaic.featureflag.service.PercentageBasedTestScenarios.PositiveScenarios.getNoFilterTestScenarios;
import static uk.co.gojoko.mosaic.featureflag.service.PercentageBasedTestScenarios.PositiveScenarios.getTestScenariosForDeviceId_Type_And_Browser;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.function.Function;
import java.util.stream.Stream;
import lombok.SneakyThrows;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.springframework.beans.factory.annotation.Autowired;
import uk.co.gojoko.mosaic.featureflag.IntegrationTest;
import uk.co.gojoko.mosaic.featureflag.entity.Device;
import uk.co.gojoko.mosaic.featureflag.entity.EnabledFeatureFlagCounter;
import uk.co.gojoko.mosaic.featureflag.entity.FeatureFlag;
import uk.co.gojoko.mosaic.featureflag.entity.Filter;
import uk.co.gojoko.mosaic.featureflag.entity.PercentageBasedCounter;
import uk.co.gojoko.mosaic.featureflag.entity.PercentageBasedRollout;
import uk.co.gojoko.mosaic.featureflag.repository.EnabledFeatureFlagCounterRepository;
import uk.co.gojoko.mosaic.featureflag.repository.FeatureFlagRepository;
import uk.co.gojoko.mosaic.featureflag.repository.PercentageBasedCounterRepository;
import uk.co.gojoko.mosaic.featureflag.repository.PercentageBasedRolloutRepository;
import uk.co.gojoko.mosaic.featureflag.strategy.PercentageBasedRolloutStrategy;
import uk.co.gojoko.mosaic.featureflag.types.FeatureType;
import uk.co.gojoko.mosaic.openapi.feature_flag_service.v0.server.models.DeviceFilter;
import uk.co.gojoko.mosaic.openapi.feature_flag_service.v0.server.models.FeatureFlagCheckRequest;
import uk.co.gojoko.mosaic.openapi.feature_flag_service.v0.server.models.SearchFilter;
import uk.co.gojoko.mosaic.openapi.feature_flag_service.v0.server.models.UpdateFeatureFlagRequest;

class FeatureFlagServiceTest extends IntegrationTest {

  @Autowired private FeatureFlagService featureFlagService;

  @Autowired private FeatureFlagRepository featureFlagRepository;
  @Autowired private PercentageBasedRolloutStrategy percentageBasedRolloutStrategy;

  @Autowired private PercentageBasedRolloutRepository percentageBasedRolloutRepository;
  @Autowired private PercentageBasedCounterRepository percentageBasedCounterRepository;
  @Autowired private EnabledFeatureFlagCounterRepository enabledFeatureFlagCounterRepository;

  @Nested
  @DisplayName("Feature Toggle")
  class FeatureToggleTests {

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
              true),
          Arguments.of(
              "Disabled for different feature flag key and no filter",
              featureFlagKey,
              UUID.randomUUID().toString(),
              null,
              null,
              false),
          Arguments.of(
              "Enabled for same device id",
              featureFlagKey,
              featureFlagKey,
              filter,
              searchFilterForEnabled,
              true),
          Arguments.of(
              "Disabled for same device id but no device type",
              featureFlagKey,
              featureFlagKey,
              filter,
              searchFilterForDisabledWithoutDeviceType,
              false),
          Arguments.of(
              "Disabled for different device id",
              featureFlagKey,
              featureFlagKey,
              filter,
              searchFilterForDisabled,
              false));
    }

    @Test
    @DisplayName("Invalid feature flag")
    void invalidFeatureFlag() {

      String featureFlagKey = "featureFlag";

      var featureFlag =
          FeatureFlag.builder()
              .featureFlagKey(featureFlagKey)
              .featureType(FeatureType.TOGGLE)
              .valid(false)
              .build();
      featureFlagRepository.save(featureFlag);

      var checkRequest = new FeatureFlagCheckRequest().featureFlagKey(featureFlagKey);

      var response = featureFlagService.getFeatureFlagResponse(checkRequest);
      assertAll(() -> assertNotNull(response), () -> assertEquals(false, response.getEnabled()));
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource(
        "uk.co.gojoko.mosaic.featureflag.service.FeatureFlagServiceTest#featureFlagOverrideDecisionScenarios")
    @DisplayName("Override decision scenarios test")
    void featureToggleOverrideDecisionScenarios(
        String scenarioName,
        String featureFlagKey,
        boolean overrideDecision,
        boolean overrideValue,
        boolean expected) {

      var featureFlag =
          FeatureFlag.builder()
              .featureFlagKey(featureFlagKey)
              .featureType(FeatureType.TOGGLE)
              .overrideDecision(overrideDecision)
              .overrideValue(overrideValue)
              .build();
      featureFlagRepository.save(featureFlag);

      var checkRequest = new FeatureFlagCheckRequest().featureFlagKey(featureFlagKey);

      var response = featureFlagService.getFeatureFlagResponse(checkRequest);
      assertAll(() -> assertNotNull(response), () -> assertEquals(expected, response.getEnabled()));
    }
  }

  @Nested
  @DisplayName("Percentage Based Rollout")
  class PercentageBasedRolloutTests {
    @ParameterizedTest(name = "{0}")
    @MethodSource("positiveTestScenariosForPercentageBasedRollout")
    @DisplayName("Positive Scenarios with device search filters")
    @SneakyThrows
    void featureToggleTestsWhenSearchFilterProvided(
        String scenarioName,
        String featureFlagKey,
        double percentageValue,
        int totalNumberOfCalls,
        int expectedNumberOfEnabledCount,
        String searchKey,
        Filter definitionFilter,
        SearchFilter searchFilter) {

      // Given
      populateDatabase(featureFlagKey, percentageValue, definitionFilter);

      // When
      var checkRequest = getCheckRequest(searchKey, searchFilter);

      int totalEnabledCount = 0;
      int totalDisabledCount = 0;
      ExecutorService executorService = Executors.newFixedThreadPool(50);
      List<Future<Boolean>> futures = new ArrayList<>(totalNumberOfCalls);
      for (int i = 0; i < totalNumberOfCalls; i++) {
        var future =
            executorService.submit(
                () -> {
                  var response = featureFlagService.getFeatureFlagResponse(checkRequest);
                  assertNotNull(response);
                  return response.getEnabled();
                });
        futures.add(future);
      }

      for (Future<Boolean> future : futures) {
        if (future.get()) {
          totalEnabledCount++;
        } else {
          totalDisabledCount++;
        }
      }
      // Then
      assertEquals(expectedNumberOfEnabledCount, totalEnabledCount);
      assertEquals(totalNumberOfCalls - expectedNumberOfEnabledCount, totalDisabledCount);
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("negativeTestScenariosForPercentageBasedRollout")
    @DisplayName("Negative Scenarios with device search filters")
    @SneakyThrows
    void percentageBasedRolloutTestsWhenSearchFilterNotMatching(
        String scenarioName,
        String featureFlagKey,
        double percentageValue,
        int totalNumberOfCalls,
        int expectedNumberOfEnabledCount,
        String searchKey,
        Filter definitionFilter,
        SearchFilter searchFilter) {

      // Given
      populateDatabase(featureFlagKey, percentageValue, definitionFilter);

      // When
      var checkRequest = getCheckRequest(searchKey, searchFilter);

      int totalEnabledCount = 0;
      int totalDisabledCount = 0;
      ExecutorService executorService = Executors.newFixedThreadPool(50);
      List<Future<Boolean>> futures = new ArrayList<>(totalNumberOfCalls);
      for (int i = 0; i < totalNumberOfCalls; i++) {
        var future =
            executorService.submit(
                () -> {
                  var response = featureFlagService.getFeatureFlagResponse(checkRequest);
                  assertNotNull(response);
                  return response.getEnabled();
                });
        futures.add(future);
      }

      for (Future<Boolean> future : futures) {
        if (future.get()) {
          totalEnabledCount++;
        } else {
          totalDisabledCount++;
        }
      }
      // Then
      assertEquals(expectedNumberOfEnabledCount, totalEnabledCount);
      assertEquals(totalNumberOfCalls, totalDisabledCount);
    }

    @Test
    @DisplayName("If expired, return default decision")
    void ifExpiredReturnDefaultDecision() {
      var featureFlag =
          FeatureFlag.builder()
              .featureFlagKey("featureFlagKey")
              .featureType(FeatureType.TOGGLE)
              .expiryAt(Instant.now().minus(1, ChronoUnit.DAYS))
              .defaultDecisionWhenExpired(false)
              .build();
      featureFlagRepository.save(featureFlag);

      var checkRequest = getCheckRequest("featureFlagKey", null);

      var response = featureFlagService.getFeatureFlagResponse(checkRequest);

      assertTrue(response.getEnabled() == false);
    }

    @Test
    @DisplayName("Percentage based rollout hashing 0% rollout")
    void percentageBasedRolloutHashingRollout0() {
      populateDatabase("key", 0.0, null);
      var checkRequest = getCheckRequest("key", null);
      int enabled = 0;
      for (int i = 0; i < 100; i++) {
        var response =
            featureFlagService.getFeatureFlagResponse(
                checkRequest.uniqueId(UUID.randomUUID().toString()));
        if (response.getEnabled()) {
          enabled += 1;
        }
      }
      assertTrue(enabled == 0);
    }

    @Test
    @DisplayName("Percentage based rollout hashing 100% rollout")
    void percentageBasedRolloutHashingRollout100() {
      populateDatabase("key", 1.0, null);
      var checkRequest = getCheckRequest("key", null);
      int enabled = 0;
      for (int i = 0; i < 100; i++) {
        var response =
            featureFlagService.getFeatureFlagResponse(
                checkRequest.uniqueId(UUID.randomUUID().toString()));
        if (response.getEnabled()) {
          enabled += 1;
        }
      }
      // large range due to small sample size
      assertTrue(enabled == 100);
    }

    @Test
    @DisplayName("Deterministic result test for hashing")
    void deterministicResultTestForHashing() {
      populateDatabase("key", 0.5, null);
      var checkRequest = getCheckRequest("key", null);
      int enabled = 0;
      String uniqueId = UUID.randomUUID().toString();
      for (int i = 0; i < 20; i++) {
        var response = featureFlagService.getFeatureFlagResponse(checkRequest.uniqueId(uniqueId));
        if (response.getEnabled()) {
          enabled += 1;
        }
      }
      // either its enabled every time or disabled every time
      assertTrue(enabled == 20 || enabled == 0);
    }

    private static FeatureFlagCheckRequest getCheckRequest(
        String searchKey, SearchFilter searchFilter) {
      return new FeatureFlagCheckRequest().featureFlagKey(searchKey).searchFilter(searchFilter);
    }

    private void populateDatabase(
        String featureFlagKey, double percentageValue, Filter definitionFilter) {
      var featureFlag =
          FeatureFlag.builder()
              .featureFlagKey(featureFlagKey)
              .featureType(FeatureType.PERCENTAGE_BASED_ROLLOUT)
              .filter(definitionFilter)
              .build();
      featureFlagRepository.save(featureFlag);

      var percentageBasedRolloutEntity =
          PercentageBasedRollout.builder()
              .featureFlagKey(featureFlagKey)
              .percentageValue(percentageValue)
              .build();

      percentageBasedRolloutRepository.save(percentageBasedRolloutEntity);
    }

    public static Stream<Arguments> positiveTestScenariosForPercentageBasedRollout() {
      var noFilterScenarios = getNoFilterTestScenarios();
      var deviceIdFilterTestScenarios = getDeviceIdFilterTestScenarios();
      var deviceIdTypeAndBrowser = getTestScenariosForDeviceId_Type_And_Browser();
      return Stream.of(noFilterScenarios, deviceIdFilterTestScenarios, deviceIdTypeAndBrowser)
          .flatMap(Function.identity());
    }

    public static Stream<Arguments> negativeTestScenariosForPercentageBasedRollout() {
      return Stream.of(
              testScenariosForDifferentDeviceId(),
              testScenariosForSameDeviceIdAndTypeButDifferentBrowser(),
              getTestScenariosForDifferentLocation(),
              getTestScenariosForDifferentBalanceSheet(),
              getTestScenariosFoUnSupportedAppVersion())
          .flatMap(Function.identity());
    }

    @Test
    @DisplayName("Invalid feature flag")
    void invalidFeatureFlag() {

      String featureFlagKey = "featureFlag";

      var featureFlag =
          FeatureFlag.builder()
              .featureFlagKey(featureFlagKey)
              .featureType(FeatureType.PERCENTAGE_BASED_ROLLOUT)
              .valid(false)
              .build();
      featureFlagRepository.save(featureFlag);

      var checkRequest = new FeatureFlagCheckRequest().featureFlagKey(featureFlagKey);

      var response = featureFlagService.getFeatureFlagResponse(checkRequest);
      assertAll(() -> assertNotNull(response), () -> assertEquals(false, response.getEnabled()));
    }

    @Test
    @DisplayName("Dont increment counter when percentage value is 0")
    void dontIncrementCounterWhenPercentageValueIs0() {
      String featureFlagKey = "featureFlag";

      var featureFlag =
          FeatureFlag.builder()
              .featureFlagKey(featureFlagKey)
              .featureType(FeatureType.PERCENTAGE_BASED_ROLLOUT)
              .valid(false)
              .build();
      featureFlagRepository.save(featureFlag);

      var percentageBasedRolloutEntity =
          PercentageBasedRollout.builder()
              .featureFlagKey(featureFlagKey)
              .percentageValue(0.0)
              .build();
      percentageBasedRolloutRepository.save(percentageBasedRolloutEntity);

      percentageBasedCounterRepository.save(
          PercentageBasedCounter.builder().featureFlagKey(featureFlagKey).build());

      var checkRequest = new FeatureFlagCheckRequest().featureFlagKey(featureFlagKey);

      for (int i = 0; i < 10; i++) {
        featureFlagService.getFeatureFlagResponse(checkRequest);
      }

      assertThat(percentageBasedCounterRepository.get(featureFlagKey).getCounter()).isEqualTo(0);
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource(
        "uk.co.gojoko.mosaic.featureflag.service.FeatureFlagServiceTest#featureFlagOverrideDecisionScenarios")
    @DisplayName("Override decision scenarios test")
    void featureToggleOverrideDecisionScenarios(
        String scenarioName,
        String featureFlagKey,
        boolean overrideDecision,
        boolean overrideValue,
        boolean expected) {

      var featureFlag =
          FeatureFlag.builder()
              .featureFlagKey(featureFlagKey)
              .featureType(FeatureType.PERCENTAGE_BASED_ROLLOUT)
              .overrideDecision(overrideDecision)
              .overrideValue(overrideValue)
              .build();
      featureFlagRepository.save(featureFlag);

      var percentageBasedRolloutEntity =
          PercentageBasedRollout.builder()
              .featureFlagKey(featureFlagKey)
              .percentageValue(1.0)
              .build();

      percentageBasedRolloutRepository.save(percentageBasedRolloutEntity);

      var checkRequest = new FeatureFlagCheckRequest().featureFlagKey(featureFlagKey);

      var response = featureFlagService.getFeatureFlagResponse(checkRequest);
      assertAll(() -> assertNotNull(response), () -> assertEquals(expected, response.getEnabled()));
    }
  }

  @Test
  @DisplayName("Get feature flag details test")
  void getFeatureFlagDetailsTest() {
    // Arrange
    String featureFlagKey = "test-feature-flag";
    var featureFlag =
        FeatureFlag.builder()
            .featureFlagKey(featureFlagKey)
            .featureType(FeatureType.PERCENTAGE_BASED_ROLLOUT)
            .valid(true)
            .build();

    var percentageBasedRollout =
        PercentageBasedRollout.builder()
            .featureFlagKey(featureFlagKey)
            .percentageValue(0.5)
            .build();
    var enabledFeatureFlagCounter =
        EnabledFeatureFlagCounter.builder()
            .featureFlagKey(featureFlagKey)
            .currentEnabledCount(10L)
            .maxEnabledCount(100)
            .build();
    featureFlagRepository.save(featureFlag);
    percentageBasedRolloutRepository.save(percentageBasedRollout);
    enabledFeatureFlagCounterRepository.save(enabledFeatureFlagCounter);
    // Act
    var featureFlagDetails = featureFlagService.getFeatureFlagDetails(featureFlagKey);

    // Assert
    assertNotNull(featureFlagDetails);
    assertEquals(featureFlagKey, featureFlagDetails.getFeatureFlagKey());
    assertEquals(
        uk.co.gojoko.mosaic.openapi.feature_flag_service.v0.server.models.FeatureType
            .PERCENTAGE_BASED_ROLLOUT,
        featureFlagDetails.getFeatureType());
    assertEquals(BigDecimal.valueOf(0.5), featureFlagDetails.getPercentageValue());
    assertEquals(BigDecimal.valueOf(100), featureFlagDetails.getMaxEnabledCount());
    assertTrue(featureFlagDetails.getValid());
  }

  @Test
  @DisplayName("Get toggle feature flag test details")
  void getFeatureFlagTestToggle() {
    // Arrange
    String featureFlagKey = "test-toggle-feature-flag";
    var featureFlag =
        FeatureFlag.builder()
            .featureFlagKey(featureFlagKey)
            .featureType(FeatureType.TOGGLE)
            .valid(true)
            .build();

    featureFlagRepository.save(featureFlag);

    // Act
    var featureFlagDetails = featureFlagService.getFeatureFlagDetails(featureFlagKey);

    // Assert
    assertNotNull(featureFlagDetails);
    assertEquals(featureFlagKey, featureFlagDetails.getFeatureFlagKey());
    assertEquals(
        uk.co.gojoko.mosaic.openapi.feature_flag_service.v0.server.models.FeatureType.TOGGLE,
        featureFlagDetails.getFeatureType());
    assertNull(featureFlagDetails.getPercentageValue());
    assertNull(featureFlagDetails.getMaxEnabledCount());
    assertTrue(featureFlagDetails.getValid());
  }

  @Test
  @DisplayName("Update feature flag test, all fields")
  void updateFeatureFlagTestAllFields() {
    var initialFeatureFlag = FeatureFlagTestData.getFeatureFlag();
    initialFeatureFlag.setFeatureType(FeatureType.PERCENTAGE_BASED_ROLLOUT);

    featureFlagRepository.save(initialFeatureFlag);
    percentageBasedRolloutRepository.save(
        PercentageBasedRollout.builder()
            .featureFlagKey(initialFeatureFlag.getFeatureFlagKey())
            .percentageValue(0.1)
            .build());

    Filter entityFilter =
        FeatureFlagTestData.getFilter(
            Device.builder().deviceType("deviceType").build(), null, null, null);

    uk.co.gojoko.mosaic.openapi.feature_flag_service.v0.server.models.Filter apiFilter =
        new uk.co.gojoko.mosaic.openapi.feature_flag_service.v0.server.models.Filter()
            .balanceSheetMap(null)
            .devices(
                List.of(
                    new uk.co.gojoko.mosaic.openapi.feature_flag_service.v0.server.models.Device()
                        .deviceType("deviceType")));

    UpdateFeatureFlagRequest updateFeatureFlagRequest =
        new UpdateFeatureFlagRequest()
            .percentageValue(BigDecimal.valueOf(0.5))
            .overrideDecision(true)
            .overrideValue(false)
            .defaultDecisionWhenExpired(false)
            .expiryAt(Instant.parse("2024-08-05T12:00:00Z"))
            .valid(false)
            .filter(apiFilter);

    var expectedFeatureFlag =
        FeatureFlag.builder()
            .featureFlagKey(initialFeatureFlag.getFeatureFlagKey())
            .featureType(FeatureType.PERCENTAGE_BASED_ROLLOUT)
            .overrideDecision(true)
            .overrideValue(false)
            .defaultDecisionWhenExpired(false)
            .expiryAt(Instant.parse("2024-08-05T12:00:00Z"))
            .valid(false)
            .filter(entityFilter)
            .build();

    var updatedFeatureFlag =
        featureFlagService.updateFeatureFlag(
            initialFeatureFlag.getFeatureFlagKey(), updateFeatureFlagRequest);

    assertThat(updatedFeatureFlag).usingRecursiveComparison().isEqualTo(expectedFeatureFlag);
  }

  @Test
  @DisplayName("Update feature flag all fields are null, feature flag should remain the same")
  void updateFeatureFlagAllFieldsAreNullFeatureFlagShouldRemainTheSame() {
    var initialFeatureFlag = FeatureFlagTestData.getFeatureFlag();
    initialFeatureFlag.setFeatureType(FeatureType.PERCENTAGE_BASED_ROLLOUT);

    featureFlagRepository.save(initialFeatureFlag);
    percentageBasedRolloutRepository.save(
        PercentageBasedRollout.builder()
            .featureFlagKey(initialFeatureFlag.getFeatureFlagKey())
            .percentageValue(0.1)
            .build());

    UpdateFeatureFlagRequest updateFeatureFlagRequest = new UpdateFeatureFlagRequest();

    var updatedFeatureFlag =
        featureFlagService.updateFeatureFlag(
            initialFeatureFlag.getFeatureFlagKey(), updateFeatureFlagRequest);

    assertThat(updatedFeatureFlag).usingRecursiveComparison().isEqualTo(initialFeatureFlag);
  }

  public static Stream<Arguments> featureFlagOverrideDecisionScenarios() {

    var featureFlagKey = UUID.randomUUID().toString();

    return Stream.of(
        Arguments.of(
            "Override decision true, override value true", featureFlagKey, true, true, true),
        Arguments.of(
            "Override decision true, override value false", featureFlagKey, true, false, false),
        Arguments.of(
            "Override decision false, override value false", featureFlagKey, false, false, true));
  }
}
