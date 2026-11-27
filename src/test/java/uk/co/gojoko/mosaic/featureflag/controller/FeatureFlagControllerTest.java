package uk.co.gojoko.mosaic.featureflag.controller;

import static java.util.Objects.isNull;
import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.ObjectMapper;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Stream;
import lombok.SneakyThrows;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.MethodSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import software.amazon.awssdk.enhanced.dynamodb.DynamoDbEnhancedClient;
import uk.co.gojoko.mosaic.featureflag.IntegrationTest;
import uk.co.gojoko.mosaic.featureflag.entity.Device;
import uk.co.gojoko.mosaic.featureflag.entity.EnabledFeatureFlagCounter;
import uk.co.gojoko.mosaic.featureflag.entity.FeatureFlag;
import uk.co.gojoko.mosaic.featureflag.entity.Filter;
import uk.co.gojoko.mosaic.featureflag.entity.PercentageBasedCounter;
import uk.co.gojoko.mosaic.featureflag.entity.PercentageBasedRollout;
import uk.co.gojoko.mosaic.featureflag.mapper.FeatureFlagRequestMapper;
import uk.co.gojoko.mosaic.featureflag.repository.EnabledFeatureFlagCounterRepository;
import uk.co.gojoko.mosaic.featureflag.repository.FeatureFlagRepository;
import uk.co.gojoko.mosaic.featureflag.repository.PercentageBasedCounterRepository;
import uk.co.gojoko.mosaic.featureflag.repository.PercentageBasedRolloutRepository;
import uk.co.gojoko.mosaic.featureflag.service.FeatureFlagTestData;
import uk.co.gojoko.mosaic.openapi.feature_flag_service.v0.server.models.BalanceSheet;
import uk.co.gojoko.mosaic.openapi.feature_flag_service.v0.server.models.DeviceFilter;
import uk.co.gojoko.mosaic.openapi.feature_flag_service.v0.server.models.FeatureFlagCheckRequest;
import uk.co.gojoko.mosaic.openapi.feature_flag_service.v0.server.models.FeatureFlagResponse;
import uk.co.gojoko.mosaic.openapi.feature_flag_service.v0.server.models.FeatureType;
import uk.co.gojoko.mosaic.openapi.feature_flag_service.v0.server.models.MobileAppFilter;
import uk.co.gojoko.mosaic.openapi.feature_flag_service.v0.server.models.SearchFilter;
import uk.co.gojoko.mosaic.openapi.feature_flag_service.v0.server.models.UpdateFeatureFlagRequest;

public class FeatureFlagControllerTest extends IntegrationTest {

  @Autowired private MockMvc mockMvc;
  @Autowired private ObjectMapper objectMapper;
  @Autowired private FeatureFlagRepository featureFlagRepository;
  @Autowired private PercentageBasedRolloutRepository percentageBasedRolloutRepository;
  @Autowired private PercentageBasedCounterRepository percentageBasedCounterRepository;
  @Autowired private EnabledFeatureFlagCounterRepository enabledFeatureFlagCounterRepository;
  @Autowired DynamoDbEnhancedClient dynamoDbEnhancedClient;
  @Autowired private FeatureFlagRequestMapper featureFlagRequestMapper;

  @SneakyThrows
  @ParameterizedTest
  @CsvSource({"PERCENTAGE_BASED_ROLLOUT, 0", "TOGGLE, 10"})
  @DisplayName("Create Feature flag success")
  void createFeatureFlagSuccess(FeatureType featureType, int maxEnabledCount) {
    var createFeatureFlagRequest = FeatureFlagTestData.getCreateFeatureFlag();
    createFeatureFlagRequest.setFeatureType(featureType);
    createFeatureFlagRequest.setMaxEnabledCount(BigDecimal.valueOf(maxEnabledCount));
    String featureFlagKey = createFeatureFlagRequest.getFeatureFlagKey();

    this.mockMvc
        .perform(
            post("/v0/feature-flag")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(createFeatureFlagRequest))
                .accept("application/json"))
        .andExpect(status().isOk())
        .andExpect(content().json(objectMapper.writeValueAsString(createFeatureFlagRequest)));
    if (maxEnabledCount > 0) {
      assertNotNull(enabledFeatureFlagCounterRepository.get(featureFlagKey));
    }
  }

  @SneakyThrows
  @ParameterizedTest
  @CsvSource({"TOGGLE, -1"})
  @DisplayName(
      "Creating Feature flag with negative maxEnabledCount, throws bad request error code.")
  void createFeatureFlagFail(FeatureType featureType, int maxEnabledCount) {
    var createFeatureFlagRequest = FeatureFlagTestData.getCreateFeatureFlag();
    createFeatureFlagRequest.setFeatureType(featureType);
    createFeatureFlagRequest.setMaxEnabledCount(BigDecimal.valueOf(maxEnabledCount));

    this.mockMvc
        .perform(
            post("/v0/feature-flag")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(createFeatureFlagRequest))
                .accept("application/json"))
        .andExpect(status().isBadRequest());
  }

  @ParameterizedTest(name = "{0}")
  @MethodSource("checkFeatureFlag200Scenarios")
  @DisplayName("Check Feature flag success")
  @SneakyThrows
  void checkFeatureFlagSuccess(
      String name,
      Function<FeatureFlag, FeatureFlag> updateFeatureFlag,
      Function<FeatureFlagCheckRequest, FeatureFlagCheckRequest> updateCheckRequest) {
    var featureFlagKey = "abc";
    var featureFlag = FeatureFlagTestData.getFeatureFlag();
    featureFlag.setFeatureFlagKey(featureFlagKey);
    updateFeatureFlag.apply(featureFlag);
    featureFlagRepository.save(featureFlag);

    var featureFlagCheckRequest = new FeatureFlagCheckRequest().featureFlagKey(featureFlagKey);
    updateCheckRequest.apply(featureFlagCheckRequest);

    FeatureFlagResponse featureFlagResponse = new FeatureFlagResponse().enabled(true);
    this.mockMvc
        .perform(
            post("/v0/feature-flag/check")
                .accept("application/json")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(featureFlagCheckRequest)))
        .andExpect(status().isOk())
        .andExpect(content().json(objectMapper.writeValueAsString(featureFlagResponse)));
  }

  private static Stream<Arguments> checkFeatureFlag200Scenarios() {
    return Stream.of(
        Arguments.of(
            "Check valid feature flag",
            (Function<FeatureFlag, FeatureFlag>)
                request -> {
                  return request;
                },
            (Function<FeatureFlagCheckRequest, FeatureFlagCheckRequest>)
                request -> {
                  return request;
                }),
        Arguments.of(
            "Check valid feature flag with filters",
            (Function<FeatureFlag, FeatureFlag>)
                featureFlag -> {
                  var deviceFilter =
                      FeatureFlagTestData.getDevice("deviceType", List.of("deviceId"), null);
                  var locationFilter = FeatureFlagTestData.getLocation(List.of("United Kingdom"));
                  var mobileFilter = FeatureFlagTestData.getMobileApp("1.5");
                  var balanceSheetFilter =
                      Map.of(
                          uk.co.gojoko.mosaic.framework.mosaiccommon.domain.BalanceSheet.A_0013,
                          true);
                  Filter filter =
                      FeatureFlagTestData.getFilter(
                          deviceFilter, balanceSheetFilter, locationFilter, mobileFilter);
                  featureFlag.setFilter(filter);
                  return featureFlag;
                },
            (Function<FeatureFlagCheckRequest, FeatureFlagCheckRequest>)
                request -> {
                  SearchFilter searchFilter =
                      new SearchFilter()
                          .deviceFilter(
                              new DeviceFilter().deviceType("deviceType").deviceId("deviceId"))
                          .mobileAppFilter(new MobileAppFilter().appVersion("1.5"))
                          .balanceSheet(BalanceSheet.A_0013)
                          .country("United Kingdom");
                  request.setSearchFilter(searchFilter);
                  return request;
                }));
  }

  @ParameterizedTest(name = "{0}")
  @DisplayName("Throw Bad Request Exception for these scenarios")
  @MethodSource("createFeatureFlag400Scenarios")
  @SneakyThrows
  void createFeatureFlags400Scenarios(
      String name,
      Function<
              uk.co.gojoko.mosaic.openapi.feature_flag_service.v0.server.models.FeatureFlag,
              uk.co.gojoko.mosaic.openapi.feature_flag_service.v0.server.models.FeatureFlag>
          updateCreateFeatureFlagRequest) {
    var createFeatureFlagRequest = FeatureFlagTestData.getCreateFeatureFlag();
    updateCreateFeatureFlagRequest.apply(createFeatureFlagRequest);
    featureFlagRepository.save(FeatureFlag.builder().featureFlagKey("existingKey").build());

    this.mockMvc
        .perform(
            post("/v0/feature-flag")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(createFeatureFlagRequest))
                .accept("application/json"))
        .andExpect(status().isBadRequest());
  }

  private static Stream<Arguments> createFeatureFlag400Scenarios() {
    return Stream.of(
        Arguments.of(
            "Percentage Based Rollout, percentage set to null",
            (Function<
                    uk.co.gojoko.mosaic.openapi.feature_flag_service.v0.server.models.FeatureFlag,
                    uk.co.gojoko.mosaic.openapi.feature_flag_service.v0.server.models.FeatureFlag>)
                request -> {
                  request.setFeatureType(FeatureType.PERCENTAGE_BASED_ROLLOUT);
                  request.setPercentageValue(null);
                  return request;
                }),
        Arguments.of(
            "Percentage Based Rollout, lower than minimum value of 0.0",
            (Function<
                    uk.co.gojoko.mosaic.openapi.feature_flag_service.v0.server.models.FeatureFlag,
                    uk.co.gojoko.mosaic.openapi.feature_flag_service.v0.server.models.FeatureFlag>)
                request -> {
                  request.setFeatureType(FeatureType.PERCENTAGE_BASED_ROLLOUT);
                  request.setPercentageValue(BigDecimal.valueOf(-0.01));
                  return request;
                }),
        Arguments.of(
            "Percentage Based Rollout, higher than max value of 1.0",
            (Function<
                    uk.co.gojoko.mosaic.openapi.feature_flag_service.v0.server.models.FeatureFlag,
                    uk.co.gojoko.mosaic.openapi.feature_flag_service.v0.server.models.FeatureFlag>)
                request -> {
                  request.setFeatureType(FeatureType.PERCENTAGE_BASED_ROLLOUT);
                  request.setPercentageValue(BigDecimal.valueOf(1.0001));
                  return request;
                }),
        Arguments.of(
            "Feature flag with featureFlagKey already exists",
            (Function<
                    uk.co.gojoko.mosaic.openapi.feature_flag_service.v0.server.models.FeatureFlag,
                    uk.co.gojoko.mosaic.openapi.feature_flag_service.v0.server.models.FeatureFlag>)
                request -> {
                  request.setFeatureType(FeatureType.TOGGLE);
                  request.setFeatureFlagKey("existingKey");
                  return request;
                }));
  }

  @Test
  @DisplayName("Update feature flag success, all fields are set")
  @SneakyThrows
  void updateFeatureFlagSuccessAllFieldsSet() {
    var initialFeatureFlag = FeatureFlagTestData.getFeatureFlag();
    initialFeatureFlag.setFeatureType(
        uk.co.gojoko.mosaic.featureflag.types.FeatureType.PERCENTAGE_BASED_ROLLOUT);
    featureFlagRepository.save(initialFeatureFlag);

    percentageBasedRolloutRepository.save(
        PercentageBasedRollout.builder()
            .featureFlagKey(initialFeatureFlag.getFeatureFlagKey())
            .percentageValue(0.1)
            .build());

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
            .maxEnabledCount(BigDecimal.valueOf(0))
            .filter(apiFilter);

    Filter entityFilter =
        FeatureFlagTestData.getFilter(
            Device.builder().deviceType("deviceType").build(), null, null, null);

    var expectedFeatureFlag =
        featureFlagRequestMapper.mapToApiModel(
            FeatureFlag.builder()
                .featureFlagKey(initialFeatureFlag.getFeatureFlagKey())
                .featureType(
                    uk.co.gojoko.mosaic.featureflag.types.FeatureType.PERCENTAGE_BASED_ROLLOUT)
                .overrideDecision(true)
                .overrideValue(false)
                .defaultDecisionWhenExpired(false)
                .expiryAt(Instant.parse("2024-08-05T12:00:00Z"))
                .valid(false)
                .filter(entityFilter)
                .build());

    var responseString =
        this.mockMvc
            .perform(
                patch("/v0/feature-flag/{featureFlagKey}", initialFeatureFlag.getFeatureFlagKey())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(updateFeatureFlagRequest))
                    .accept("application/json"))
            .andExpect(status().isOk())
            .andReturn()
            .getResponse()
            .getContentAsString();

    var newPercentage =
        percentageBasedRolloutRepository.get(initialFeatureFlag.getFeatureFlagKey()).get();

    uk.co.gojoko.mosaic.openapi.feature_flag_service.v0.server.models.FeatureFlag response =
        objectMapper.readValue(
            responseString,
            uk.co.gojoko.mosaic.openapi.feature_flag_service.v0.server.models.FeatureFlag.class);
    assertThat(response).usingRecursiveComparison().isEqualTo(expectedFeatureFlag);
    assertThat(newPercentage.getPercentageValue()).isEqualTo(0.5);
  }

  @Test
  @DisplayName("Update feature flag that uses EnabledFeatureFlagCounter")
  @SneakyThrows
  void updateFeatureFlagThatUsesEnabledFeatureFlagCounter() {
    UpdateFeatureFlagRequest updateFeatureFlagRequest = new UpdateFeatureFlagRequest();
    updateFeatureFlagRequest.setMaxEnabledCount(BigDecimal.valueOf(7));
    var featureFlag = FeatureFlagTestData.getFeatureFlag();
    featureFlagRepository.save(featureFlag);

    EnabledFeatureFlagCounter enabledFeatureFlagCounter =
        EnabledFeatureFlagCounter.builder()
            .featureFlagKey(featureFlag.getFeatureFlagKey())
            .maxEnabledCount(10)
            .build();
    enabledFeatureFlagCounterRepository.save(enabledFeatureFlagCounter);

    for (int i = 0; i < 8; i++) {
      enabledFeatureFlagCounterRepository.update(enabledFeatureFlagCounter);
    }

    this.mockMvc
        .perform(
            patch("/v0/feature-flag/{featureFlagKey}", featureFlag.getFeatureFlagKey())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(updateFeatureFlagRequest))
                .accept("application/json"))
        .andExpect(status().isBadRequest());
  }

  @SneakyThrows
  @Test
  @DisplayName("update a feature flag that wants to start using a requests based counter")
  void updateFeatureFlagThatWantsToUseEnabledFeatureFlagCounter() {
    int maxEnabledCount = 10;
    int currentEnabledCount = 0;
    UpdateFeatureFlagRequest updateFeatureFlagRequest = new UpdateFeatureFlagRequest();
    updateFeatureFlagRequest.setMaxEnabledCount(BigDecimal.valueOf(maxEnabledCount));
    var featureFlag = FeatureFlagTestData.getFeatureFlag();
    featureFlagRepository.save(featureFlag);

    this.mockMvc
        .perform(
            patch("/v0/feature-flag/{featureFlagKey}", featureFlag.getFeatureFlagKey())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(updateFeatureFlagRequest))
                .accept("application/json"))
        .andExpect(status().isOk());
    EnabledFeatureFlagCounter enabledFeatureFlagCounter =
        enabledFeatureFlagCounterRepository.get(featureFlag.getFeatureFlagKey()).get();
    assertNotNull(enabledFeatureFlagCounter);
    assertEquals(maxEnabledCount, enabledFeatureFlagCounter.getMaxEnabledCount());
    assertEquals(currentEnabledCount, enabledFeatureFlagCounter.getCurrentEnabledCount());
  }

  @Test
  @DisplayName("Update feature flag success, all fields are null")
  @SneakyThrows
  void updateFeatureFlagSuccessNullFields() {
    UpdateFeatureFlagRequest updateFeatureFlagRequest = new UpdateFeatureFlagRequest();

    var featureFlag = FeatureFlagTestData.getFeatureFlag();
    featureFlagRepository.save(featureFlag);

    var responseString =
        this.mockMvc
            .perform(
                patch("/v0/feature-flag/{featureFlagKey}", featureFlag.getFeatureFlagKey())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(updateFeatureFlagRequest))
                    .accept("application/json"))
            .andExpect(status().isOk())
            .andReturn()
            .getResponse()
            .getContentAsString();

    uk.co.gojoko.mosaic.openapi.feature_flag_service.v0.server.models.FeatureFlag response =
        objectMapper.readValue(
            responseString,
            uk.co.gojoko.mosaic.openapi.feature_flag_service.v0.server.models.FeatureFlag.class);
    assertThat(response)
        .usingRecursiveComparison()
        .isEqualTo(featureFlagRequestMapper.mapToApiModel(featureFlag));
  }

  @Test
  @DisplayName("Updating feature flag that doesnt exist, should throw exception")
  @SneakyThrows
  void updatingFeatureFlagThatDoesntExistShouldThrowException() {
    UpdateFeatureFlagRequest updateFeatureFlagRequest = new UpdateFeatureFlagRequest();
    this.mockMvc
        .perform(
            patch("/v0/feature-flag/{featureFlagKey}", "featureFlagKeyDoesntExist")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(updateFeatureFlagRequest))
                .accept("application/json"))
        .andExpect(status().isNotFound());
  }

  @Test
  @DisplayName("Delete feature flag successfully")
  @SneakyThrows
  void deleteFeatureFlagSuccessfully() {
    var featureFlag = FeatureFlagTestData.getFeatureFlag();
    featureFlag.setFeatureType(
        uk.co.gojoko.mosaic.featureflag.types.FeatureType.PERCENTAGE_BASED_ROLLOUT);
    featureFlagRepository.save(featureFlag);
    percentageBasedRolloutRepository.save(
        PercentageBasedRollout.builder()
            .featureFlagKey(featureFlag.getFeatureFlagKey())
            .percentageValue(0.2)
            .build());
    percentageBasedCounterRepository.save(
        PercentageBasedCounter.builder()
            .featureFlagKey(featureFlag.getFeatureFlagKey())
            .counter(5L)
            .build());

    this.mockMvc
        .perform(delete("/v0/feature-flag/{featureFlagKey}", featureFlag.getFeatureFlagKey()))
        .andExpect(status().isOk());

    System.out.println(percentageBasedRolloutRepository.get(featureFlag.getFeatureFlagKey()));
    System.out.println(percentageBasedCounterRepository.get(featureFlag.getFeatureFlagKey()));

    assertTrue(isNull(featureFlagRepository.get(featureFlag.getFeatureFlagKey())));
    assertTrue(percentageBasedRolloutRepository.get(featureFlag.getFeatureFlagKey()).isEmpty());
    assertTrue(isNull(percentageBasedCounterRepository.get(featureFlag.getFeatureFlagKey())));
  }

  @Test
  @DisplayName("Deleting feature flag that doesnt exist, should throw exception")
  @SneakyThrows
  void deletingFeatureFlagThatDoesntExistShouldThrowException() {
    this.mockMvc
        .perform(
            delete("/v0/feature-flag/{featureFlagKey}", "featureFlagKeyDoesntExist")
                .contentType(MediaType.APPLICATION_JSON)
                .accept("application/json"))
        .andExpect(status().isNotFound());
  }
}
