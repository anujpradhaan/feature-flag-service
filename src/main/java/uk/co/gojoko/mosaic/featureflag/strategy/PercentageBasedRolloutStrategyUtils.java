package uk.co.gojoko.mosaic.featureflag.strategy;

import java.math.BigInteger;
import org.apache.commons.codec.digest.MurmurHash3;

public class PercentageBasedRolloutStrategyUtils {

  /*
     Formula for Enabling
     1. double interval = 100.0 / rolloutPercentage
     2. currentRequestCount % interval < 1
     if return value less than 1 then feature is enabled, else disabled
  */
  public static boolean shouldEnableFeatureByCounter(
      double rolloutPercentage, long currentRequestCount) {
    if (rolloutPercentage < 0.0 || rolloutPercentage > 1.0) {
      throw new IllegalArgumentException("Rollout percentage must be between 0 and 100%");
    }

    // .001 %
    // Last supported value for this is .001 % which means
    // .01 = 1% -> one in every 100th request
    // .001 = .1% -> one in every 1000th request
    // .0001 = .01% -> one in every 10000th request
    if (rolloutPercentage <= 0.0) {
      return false;
    }

    double interval = 1.0 / rolloutPercentage;
    // Check if the feature should be enabled for the current request count
    return (currentRequestCount % interval) < 1;
  }

  public static boolean shouldEnableFeatureByHashing(double rolloutPercentage, String idToHash) {
    if (rolloutPercentage < 0.0 || rolloutPercentage > 1.0) {
      throw new IllegalArgumentException("Rollout percentage must be between 0 and 100%");
    }

    // hash128 returns a 128-bit number in two 64 bit parts
    var hash = MurmurHash3.hash128(idToHash.getBytes());
    BigInteger high = BigInteger.valueOf(hash[0]);
    BigInteger low = BigInteger.valueOf(hash[1]);
    BigInteger hashValue = high.shiftLeft(64).add(low);

    var assignedPercentage = hashValue.mod(BigInteger.valueOf(100));
    return (assignedPercentage.intValue() < rolloutPercentage * 100);
  }
}
