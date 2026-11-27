package uk.co.gojoko.mosaic.featureflag.mapper;

import org.mapstruct.Mapper;
import uk.co.gojoko.mosaic.featureflag.entity.EnabledFeatureFlagCounter;
import uk.co.gojoko.mosaic.featureflag.entity.FeatureFlag;
import uk.co.gojoko.mosaic.featureflag.entity.PercentageBasedRollout;
import uk.co.gojoko.mosaic.framework.mosaiccommon.domain.BalanceSheet;

@Mapper(componentModel = "spring")
public interface FeatureFlagRequestMapper {

  FeatureFlag mapToEntity(
      uk.co.gojoko.mosaic.openapi.feature_flag_service.v0.server.models.FeatureFlag
          createFeatureFlag);

  PercentageBasedRollout mapToPercentageBasedRolloutEntity(
      uk.co.gojoko.mosaic.openapi.feature_flag_service.v0.server.models.FeatureFlag
          createFeatureFlag);

  uk.co.gojoko.mosaic.openapi.feature_flag_service.v0.server.models.FeatureFlag mapToApiModel(
      FeatureFlag createFeatureFlag);

  EnabledFeatureFlagCounter enabledFeatureFlagCounter(
      uk.co.gojoko.mosaic.openapi.feature_flag_service.v0.server.models.FeatureFlag
          createFeatureFlag);

  BalanceSheet mapBalanceSheet(String balanceSheet);
}
