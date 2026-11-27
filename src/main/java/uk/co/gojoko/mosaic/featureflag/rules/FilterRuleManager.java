package uk.co.gojoko.mosaic.featureflag.rules;

import static com.google.common.base.Preconditions.checkArgument;
import static java.util.Objects.isNull;
import static java.util.Objects.nonNull;
import static java.util.concurrent.CompletableFuture.supplyAsync;

import java.util.concurrent.CompletableFuture;
import java.util.stream.Stream;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.stereotype.Component;
import uk.co.gojoko.mosaic.featureflag.entity.FeatureFlag;
import uk.co.gojoko.mosaic.openapi.feature_flag_service.v0.server.models.FeatureFlagCheckRequest;

@Component
@RequiredArgsConstructor
@Log4j2
public class FilterRuleManager {

  private final DeviceFilterRule deviceFilterRule;
  private final BalanceSheetFilterRule balanceSheetFilterRule;
  private final LocationFilterRule locationFilterRule;
  private final MobileAppFilterRule mobileAppFilterRule;

  public boolean execute(
      final FeatureFlagCheckRequest featureFlagCheckRequest, final FeatureFlag featureFlagEntity) {
    checkArgument(nonNull(featureFlagCheckRequest));
    checkArgument(nonNull(featureFlagEntity));

    if (isNull(featureFlagEntity.getFilter())) {
      // if no filter then all the requests are allowed as all filter rules will pass
      log.debug(
          "No filter defined for feature flag key = {}, defaulting to true",
          featureFlagEntity.getFeatureFlagKey());
      return Boolean.TRUE;
    }

    // Refactor them into a single class so that its unit testable.
    var searchCountry = featureFlagCheckRequest.getSearchFilter().getCountry();
    var searchBalanceSheet = featureFlagCheckRequest.getSearchFilter().getBalanceSheet();
    var searchMobileAppFilter = featureFlagCheckRequest.getSearchFilter().getMobileAppFilter();

    var featureFlagKey = featureFlagEntity.getFeatureFlagKey();
    var locationInFeatureFlag = featureFlagEntity.getFilter().getLocation();
    var balanceSheetsInFeatureFlag = featureFlagEntity.getFilter().getBalanceSheetMap();
    var mobileAppInFeatureFlag = featureFlagEntity.getFilter().getMobileApp();

    CompletableFuture<Boolean> deviceFilterFuture =
        supplyAsync(
            () ->
                deviceFilterRule.match(
                    featureFlagEntity.getFeatureFlagKey(),
                    featureFlagCheckRequest.getSearchFilter().getDeviceFilter(),
                    featureFlagEntity.getFilter().getDevices()));

    CompletableFuture<Boolean> countryFilterFuture =
        supplyAsync(
            () -> locationFilterRule.match(featureFlagKey, searchCountry, locationInFeatureFlag));
    CompletableFuture<Boolean> balanceSheetFilterFuture =
        supplyAsync(
            () ->
                balanceSheetFilterRule.match(
                    featureFlagKey, searchBalanceSheet, balanceSheetsInFeatureFlag));
    CompletableFuture<Boolean> mobileAppFilterFuture =
        supplyAsync(
            () ->
                mobileAppFilterRule.match(
                    featureFlagKey, searchMobileAppFilter, mobileAppInFeatureFlag));

    return Stream.of(
            deviceFilterFuture,
            countryFilterFuture,
            balanceSheetFilterFuture,
            mobileAppFilterFuture)
        .map(CompletableFuture::join)
        .allMatch(Boolean.TRUE::equals);
  }
}
