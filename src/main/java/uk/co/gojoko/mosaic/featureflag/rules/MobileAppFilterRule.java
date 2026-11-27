package uk.co.gojoko.mosaic.featureflag.rules;

import static java.util.Objects.isNull;

import lombok.extern.log4j.Log4j2;
import org.apache.maven.artifact.versioning.ComparableVersion;
import org.springframework.stereotype.Component;
import uk.co.gojoko.mosaic.featureflag.entity.MobileApp;
import uk.co.gojoko.mosaic.openapi.feature_flag_service.v0.server.models.MobileAppFilter;

@Component
@Log4j2
public class MobileAppFilterRule {

  /**
   * Following rules apply:
   * <li>
   *
   *     <ol>
   * </ol>
   *
   * @param featureFlagKey
   * @param mobileAppFilter
   * @param mobileApp
   * @return
   */
  public boolean match(
      String featureFlagKey, MobileAppFilter mobileAppFilter, MobileApp mobileApp) {
    // Nothing to compare for mobileApp in feature flag so will be considered true.
    // Null means we want to allow all mobileApps
    if (isNull(mobileApp)) {
      log.debug("No mobile app is defined in feature flag, thus allowing all");
      return Boolean.TRUE;
    }

    // if feature flag is set up for some specific set of mobileApps and no input mobile was passed
    // then false always
    if (isNull(mobileAppFilter)) {
      log.debug(
          "A mobile app filter is expected in the feature flag and none provided thus can't allow"
              + " the feature to pass");
      return Boolean.FALSE;
    }

    var appVersionSupported =
        isSupportedVersion(mobileAppFilter.getAppVersion(), mobileApp.getMinimumSupportedVersion());
    log.info(
        "MobileAppFilterRule result : FeatureKey = {}, appVersionSupported = {}",
        featureFlagKey,
        appVersionSupported);
    return appVersionSupported;
  }

  // min version should always be less than provided to allow the provided version.
  // iif the provided version is less than min then don't allow that version
  private boolean isSupportedVersion(String appVersion, String minimumSupportedVersion) {
    var minSupportedVersion = new ComparableVersion(minimumSupportedVersion);
    var providedVersion = new ComparableVersion(appVersion);

    return minSupportedVersion.compareTo(providedVersion) <= 0;
  }
}
