package uk.co.gojoko.mosaic.featureflag.converter;

import software.amazon.awssdk.enhanced.dynamodb.AttributeConverter;
import software.amazon.awssdk.enhanced.dynamodb.AttributeValueType;
import software.amazon.awssdk.enhanced.dynamodb.EnhancedType;
import software.amazon.awssdk.services.dynamodb.model.AttributeValue;
import uk.co.gojoko.mosaic.featureflag.types.FeatureType;

public class FeatureTypeConverter implements AttributeConverter<FeatureType> {
  @Override
  public AttributeValue transformFrom(FeatureType featureType) {
    return AttributeValue.builder().s(featureType.name()).build();
  }

  @Override
  public FeatureType transformTo(AttributeValue attributeValue) {
    return FeatureType.valueOf(attributeValue.s());
  }

  @Override
  public EnhancedType<FeatureType> type() {
    return EnhancedType.of(FeatureType.class);
  }

  @Override
  public AttributeValueType attributeValueType() {
    return AttributeValueType.S;
  }
}
