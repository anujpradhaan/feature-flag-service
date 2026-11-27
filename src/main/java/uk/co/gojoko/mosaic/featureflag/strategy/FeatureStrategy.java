package uk.co.gojoko.mosaic.featureflag.strategy;

import uk.co.gojoko.mosaic.openapi.feature_flag_service.v0.server.models.FeatureFlagCheckRequest;
import uk.co.gojoko.mosaic.openapi.feature_flag_service.v0.server.models.FeatureFlagResponse;

public interface FeatureStrategy {
  FeatureFlagResponse checkFeature(FeatureFlagCheckRequest featureFlagCheckRequest);
}
