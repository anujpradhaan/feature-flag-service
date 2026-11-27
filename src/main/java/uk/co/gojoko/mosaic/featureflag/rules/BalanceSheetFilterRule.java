package uk.co.gojoko.mosaic.featureflag.rules;

import static java.util.Objects.isNull;
import static org.springframework.util.CollectionUtils.isEmpty;

import java.util.Map;
import lombok.extern.log4j.Log4j2;
import org.springframework.stereotype.Component;
import uk.co.gojoko.mosaic.framework.mosaiccommon.domain.BalanceSheet;

@Component
@Log4j2
public class BalanceSheetFilterRule {

  /**
   * Following rules apply:
   * <li>
   *
   *     <ol>
   *       Device should be not null while creating the feature flag. if this is not created then
   *       incoming device filter will always return true
   * </ol>
   *
   * <ol>
   *   If any attribute of device is defined as null then it won't be compared. and will always
   *   result in true
   * </ol>
   *
   * <ol>
   *   If any input device filter is null or even if attribute are null then will be ignored when FF
   *   device has some value. Otherwise there is no benefit in comparing null values
   * </ol>
   *
   * @param featureFlagKey
   * @param balanceSheet
   * @param balanceSheetMap
   * @return
   */
  public boolean match(
      String featureFlagKey,
      uk.co.gojoko.mosaic.openapi.feature_flag_service.v0.server.models.BalanceSheet balanceSheet,
      Map<BalanceSheet, Boolean> balanceSheetMap) {
    // Nothing to compare for balance sheets in feature flag so will be considered true.
    // Null means we want to allow all balance sheets
    if (isEmpty(balanceSheetMap)) {
      log.debug("No balance sheet is defined in feature flag, thus allowing all devices");
      return Boolean.TRUE;
    }

    // if feature flag is set up for some specific balance sheets and no input balance sheet was
    // passed then
    if (isNull(balanceSheet)) {
      log.debug(
          "A balance sheet filter is expected in the feature flag and none provided thus can't"
              + " allow the feature to pass");
      return Boolean.FALSE;
    }

    var balanceSheetMatch = balanceSheetMap.containsKey(BalanceSheet.valueOf(balanceSheet.name()));

    log.info(
        "BalanceSheetFilterRule result : FeatureKey = {}, balanceSheetMatch = {}",
        featureFlagKey,
        balanceSheetMatch);
    return balanceSheetMatch;
  }
}
