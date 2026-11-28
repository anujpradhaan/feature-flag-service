package uk.co.gojoko.mosaic.featureflag.mapper;

import org.mapstruct.Mapper;
import uk.co.gojoko.mosaic.featureflag.model.Filter;

@Mapper(componentModel = "spring")
public interface FilterMapper {

  uk.co.gojoko.mosaic.featureflag.entity.Filter mapFilter(Filter filter);
}
