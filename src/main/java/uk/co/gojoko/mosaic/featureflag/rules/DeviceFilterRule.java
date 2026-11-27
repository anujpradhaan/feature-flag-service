package uk.co.gojoko.mosaic.featureflag.rules;

import static java.util.Objects.isNull;
import static org.apache.commons.lang3.StringUtils.isBlank;

import java.util.List;
import lombok.extern.log4j.Log4j2;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;
import uk.co.gojoko.mosaic.featureflag.entity.Device;
import uk.co.gojoko.mosaic.openapi.feature_flag_service.v0.server.models.DeviceFilter;

@Component
@Log4j2
public class DeviceFilterRule {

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
   * @param deviceFilter
   * @param devices
   * @return
   */
  public boolean match(
      final String featureFlagKey, final DeviceFilter deviceFilter, final List<Device> devices) {
    if (CollectionUtils.isEmpty(devices)) {
      log.debug("No device is defined in feature flag, thus allowing all devices");
      return Boolean.TRUE;
    }
    return devices.stream().allMatch((device) -> match(featureFlagKey, deviceFilter, device));
  }

  private boolean match(String featureFlagKey, DeviceFilter deviceFilter, Device device) {
    // Nothing to compare for device in feature flag so will be considered true.
    // Null means we want to allow all devices
    if (isNull(device)) {
      log.debug("No device is defined in feature flag, thus allowing all devices");
      return Boolean.TRUE;
    }

    // if feature flag is set up for some specific device and no input device was passed then
    if (isNull(deviceFilter)) {
      log.debug(
          "A device filter is expected in the feature flag and none provided thus can't allow the"
              + " feature to pass");
      return Boolean.FALSE;
    }

    var deviceTypeMatch = isDeviceTypeMatch(deviceFilter, device);
    var browserMatch = isBrowserMatch(deviceFilter, device);
    var deviceIdMatch = isDeviceIdMatch(deviceFilter, device);
    log.info(
        "DeviceFilterRule result : FeatureKey = {}, deviceTypeMatch = {}, browserMatch = {},"
            + " deviceIdMatch = {}",
        featureFlagKey,
        deviceTypeMatch,
        browserMatch,
        deviceIdMatch);
    return deviceTypeMatch && browserMatch && deviceIdMatch;
  }

  private static boolean isDeviceIdMatch(DeviceFilter deviceFilter, Device device) {
    // No device id defined with feature flag, thus allow all.
    if (CollectionUtils.isEmpty(device.getDeviceIds())) {
      return Boolean.TRUE;
    }

    // Device id is provided with feature flag, but not with search request, thus always false.
    if (isBlank(deviceFilter.getDeviceId())) {
      return Boolean.FALSE;
    }
    return device.getDeviceIds().contains(deviceFilter.getDeviceId());
  }

  private static boolean isBrowserMatch(DeviceFilter deviceFilter, Device device) {
    // No browser is defined with feature flag, thus allow all.
    if (CollectionUtils.isEmpty(device.getBrowsers())) {
      return Boolean.TRUE;
    }

    // Browser is provided with feature flag, but not with search request, thus always false.
    if (isBlank(deviceFilter.getBrowser())) {
      return Boolean.FALSE;
    }
    return device.getBrowsers().contains(deviceFilter.getBrowser());
  }

  private static boolean isDeviceTypeMatch(DeviceFilter deviceFilter, Device device) {
    // No device type is defined with feature flag, thus allow all.
    if (isBlank(device.getDeviceType())) {
      return Boolean.TRUE;
    }

    // Device type is provided with feature flag, but not with search request, thus always false.
    if (isBlank(deviceFilter.getDeviceType())) {
      return Boolean.FALSE;
    }
    return device.getDeviceType().equals(deviceFilter.getDeviceType());
  }
}
