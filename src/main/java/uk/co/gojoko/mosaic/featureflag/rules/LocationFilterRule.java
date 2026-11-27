package uk.co.gojoko.mosaic.featureflag.rules;

import static java.util.Objects.isNull;
import static org.apache.commons.lang3.StringUtils.isBlank;

import lombok.extern.log4j.Log4j2;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;
import uk.co.gojoko.mosaic.featureflag.entity.Location;

@Component
@Log4j2
public class LocationFilterRule {

  /**
   * Following rules apply:
   * <li>
   *
   *     <ol>
   * </ol>
   *
   * @param featureFlagKey
   * @param country
   * @param location
   * @return
   */
  public boolean match(String featureFlagKey, String country, Location location) {
    // Nothing to compare for location in feature flag so will be considered true.
    // Null means we want to allow all locations
    if (isNull(location)) {
      log.debug("No device is defined in feature flag, thus allowing all devices");
      return Boolean.TRUE;
    }

    // if feature flag is set up for some specific set of countries and no input country was passed
    // then
    if (isBlank(country)) {
      log.debug(
          "A country filter is expected in the feature flag and none provided thus can't allow the"
              + " feature to pass");
      return Boolean.FALSE;
    }

    var countryMatch = isCountryMatch(country, location);
    log.info(
        "LocationFilterRule result : FeatureKey = {}, countryMatch = {}",
        featureFlagKey,
        countryMatch);
    return countryMatch;
  }

  private boolean isCountryMatch(String country, Location location) {
    if (CollectionUtils.isEmpty(location.getCountries())) {
      return Boolean.TRUE;
    }
    return location.getCountries().contains(country);
  }
}
