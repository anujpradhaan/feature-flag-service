package uk.co.gojoko.mosaic.featureflag.mapper;

import org.mapstruct.Mapper;
import uk.co.gojoko.mosaic.featureflag.entity.EnabledFeatureFlagCounter;
import uk.co.gojoko.mosaic.featureflag.entity.FeatureFlag;
import uk.co.gojoko.mosaic.featureflag.entity.PercentageBasedRollout;

@Mapper(componentModel = "spring")
public interface FeatureFlagRequestMapper {

  FeatureFlag mapToEntity(uk.co.gojoko.mosaic.featureflag.model.FeatureFlag createFeatureFlag);

  PercentageBasedRollout mapToPercentageBasedRolloutEntity(
      uk.co.gojoko.mosaic.featureflag.model.FeatureFlag createFeatureFlag);

  uk.co.gojoko.mosaic.featureflag.model.FeatureFlag mapToApiModel(FeatureFlag createFeatureFlag);

  EnabledFeatureFlagCounter enabledFeatureFlagCounter(
      uk.co.gojoko.mosaic.featureflag.model.FeatureFlag createFeatureFlag);
}
