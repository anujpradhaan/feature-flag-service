package uk.co.gojoko.mosaic.featureflag.mapper;

import org.mapstruct.Mapper;
import uk.co.gojoko.mosaic.openapi.feature_flag_service.v0.server.models.Filter;

@Mapper
public interface FilterMapper {

  uk.co.gojoko.mosaic.featureflag.entity.Filter mapFilter(Filter filter);
}
