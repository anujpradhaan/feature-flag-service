package uk.co.gojoko.mosaic.featureflag.repository;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

import java.util.Map;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;
import org.springframework.beans.factory.annotation.Autowired;
import uk.co.gojoko.mosaic.featureflag.IntegrationTest;
import uk.co.gojoko.mosaic.featureflag.entity.FeatureFlag;
import uk.co.gojoko.mosaic.featureflag.entity.Filter;
import uk.co.gojoko.mosaic.featureflag.types.FeatureType;
import uk.co.gojoko.mosaic.framework.mosaiccommon.domain.BalanceSheet;

class CreateFeatureFlagRepositoryTest extends IntegrationTest {

  @Autowired private FeatureFlagRepository featureFlagRepository;

  @Test
  @DisplayName("save feature flag successfully without any error")
  void saveFeatureFlagSuccessfullyWithoutAnyError() {
    var featureFlagKey = "abc";
    var featureFlag =
        FeatureFlag.builder()
            .featureFlagKey(featureFlagKey)
            .featureType(FeatureType.TOGGLE)
            .build();
    var returnedFeatureFlag = featureFlagRepository.save(featureFlag);
    assertAll(
        () -> assertNotNull(returnedFeatureFlag),
        () -> assertEquals(featureFlagKey, returnedFeatureFlag.getFeatureFlagKey()),
        () -> assertEquals(featureFlagKey, returnedFeatureFlag.getFeatureFlagKey()),
        () -> assertEquals(FeatureType.TOGGLE, returnedFeatureFlag.getFeatureType()),
        () -> assertNull(returnedFeatureFlag.getFilter()),
        () -> assertNull(returnedFeatureFlag.getExpiryAt()));
  }

  @Test
  @DisplayName("save feature flag with features without any error")
  void saveFeatureFlagWithFeaturesWithoutAnyError() {
    var featureFlagKey = "xyz";
    var filter =
        Filter.builder().balanceSheetMap(Map.of(BalanceSheet.A_0013, Boolean.TRUE)).build();
    var featureFlag =
        FeatureFlag.builder()
            .featureFlagKey(featureFlagKey)
            .featureType(FeatureType.TOGGLE)
            .filter(filter)
            .build();
    var returnedFeatureFlag = featureFlagRepository.save(featureFlag);
    assertAll(
        () -> assertNotNull(returnedFeatureFlag),
        () -> assertEquals(featureFlagKey, returnedFeatureFlag.getFeatureFlagKey()),
        () -> assertEquals(featureFlagKey, returnedFeatureFlag.getFeatureFlagKey()),
        () -> assertEquals(FeatureType.TOGGLE, returnedFeatureFlag.getFeatureType()),
        () -> assertNull(returnedFeatureFlag.getExpiryAt()),
        () -> assertEquals(filter, returnedFeatureFlag.getFilter()));
  }

  @Nested
  @DisplayName("Create, Update, Load, delete a feature flag")
  @TestMethodOrder(MethodOrderer.OrderAnnotation.class)
  class TestCasesForCreatingUpdatingAndDeletingACreateFeatureFlag {
    @Test
    @DisplayName("1. create feature flag with features without any error")
    @Order(1)
    void createFeatureFlagWithFeaturesWithoutAnyError() {
      var featureFlagKey = "a-random-feature-flag";
      var filter =
          Filter.builder().balanceSheetMap(Map.of(BalanceSheet.A_0013, Boolean.TRUE)).build();
      var featureFlag =
          FeatureFlag.builder()
              .featureFlagKey(featureFlagKey)
              .featureType(FeatureType.TOGGLE)
              .filter(filter)
              .build();
      var returnedFeatureFlag = featureFlagRepository.save(featureFlag);
      assertAll(
          () -> assertNotNull(returnedFeatureFlag),
          () -> assertEquals(featureFlagKey, returnedFeatureFlag.getFeatureFlagKey()),
          () -> assertEquals(featureFlagKey, returnedFeatureFlag.getFeatureFlagKey()),
          () -> assertEquals(FeatureType.TOGGLE, returnedFeatureFlag.getFeatureType()),
          () -> assertNull(returnedFeatureFlag.getExpiryAt()),
          () -> assertEquals(filter, returnedFeatureFlag.getFilter()));
    }

    @Test
    @DisplayName("2. update feature flag with features without any error")
    @Order(2)
    void updateFeatureFlagWithFeaturesWithoutAnyError() {
      var featureFlagKey = "a-random-feature-flag";
      var filter =
          Filter.builder()
              .balanceSheetMap(
                  Map.of(
                      BalanceSheet.A_0013, Boolean.TRUE,
                      BalanceSheet.BS_0001, Boolean.TRUE,
                      BalanceSheet.C_0002, Boolean.TRUE))
              .build();
      var featureFlag =
          FeatureFlag.builder()
              .featureFlagKey(featureFlagKey)
              .featureType(FeatureType.TOGGLE)
              .filter(filter)
              .build();
      var returnedFeatureFlag = featureFlagRepository.update(featureFlag);
      assertAll(
          () -> assertNotNull(returnedFeatureFlag),
          () -> assertEquals(featureFlagKey, returnedFeatureFlag.getFeatureFlagKey()),
          () -> assertEquals(featureFlagKey, returnedFeatureFlag.getFeatureFlagKey()),
          () -> assertEquals(FeatureType.TOGGLE, returnedFeatureFlag.getFeatureType()),
          () -> assertNull(returnedFeatureFlag.getExpiryAt()),
          () -> assertEquals(filter, returnedFeatureFlag.getFilter()));
    }

    @Test
    @DisplayName("3. load feature flag with features without any error")
    @Order(3)
    void loadFeatureFlagWithFeaturesWithoutAnyError() {
      var featureFlagKey = "a-random-feature-flag";

      var returnedFeatureFlag =
          featureFlagRepository.get("a-random-feature-flag", FeatureFlag.class);
      assertAll(
          () -> assertNotNull(returnedFeatureFlag),
          () -> assertEquals(featureFlagKey, returnedFeatureFlag.getFeatureFlagKey()),
          () -> assertEquals(featureFlagKey, returnedFeatureFlag.getFeatureFlagKey()),
          () -> assertEquals(FeatureType.TOGGLE, returnedFeatureFlag.getFeatureType()),
          () -> assertNull(returnedFeatureFlag.getExpiryAt()),
          () ->
              assertEquals(
                  Map.of(
                      BalanceSheet.A_0013, Boolean.TRUE,
                      BalanceSheet.BS_0001, Boolean.TRUE,
                      BalanceSheet.C_0002, Boolean.TRUE),
                  returnedFeatureFlag.getFilter().getBalanceSheetMap()));
    }
  }
}
