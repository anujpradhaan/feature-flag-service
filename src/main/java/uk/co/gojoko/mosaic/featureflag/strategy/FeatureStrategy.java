package uk.co.gojoko.mosaic.featureflag.strategy;

import uk.co.gojoko.mosaic.featureflag.model.FeatureFlagCheckRequest;
import uk.co.gojoko.mosaic.featureflag.model.FeatureFlagResponse;

public interface FeatureStrategy {
  FeatureFlagResponse checkFeature(FeatureFlagCheckRequest featureFlagCheckRequest);
}
