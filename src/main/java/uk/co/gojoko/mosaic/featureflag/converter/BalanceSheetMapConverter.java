package uk.co.gojoko.mosaic.featureflag.converter;

import java.util.EnumMap;
import java.util.HashMap;
import java.util.Map;
import software.amazon.awssdk.enhanced.dynamodb.AttributeConverter;
import software.amazon.awssdk.enhanced.dynamodb.AttributeValueType;
import software.amazon.awssdk.enhanced.dynamodb.EnhancedType;
import software.amazon.awssdk.services.dynamodb.model.AttributeValue;
import uk.co.gojoko.mosaic.framework.mosaiccommon.domain.BalanceSheet;

public class BalanceSheetMapConverter implements AttributeConverter<Map<BalanceSheet, Boolean>> {

  @Override
  public AttributeValue transformFrom(Map<BalanceSheet, Boolean> balanceSheetBooleanMap) {
    Map<String, AttributeValue> attributeValueMap = new HashMap<>();
    for (Map.Entry<BalanceSheet, Boolean> entry : balanceSheetBooleanMap.entrySet()) {
      attributeValueMap.put(
          entry.getKey().getAdpName(), AttributeValue.builder().bool(entry.getValue()).build());
    }
    return AttributeValue.builder().m(attributeValueMap).build();
  }

  @Override
  public Map<BalanceSheet, Boolean> transformTo(AttributeValue attributeValue) {
    Map<BalanceSheet, Boolean> featureFlagMap = new EnumMap<>(BalanceSheet.class);
    Map<String, AttributeValue> attributeValueMap = attributeValue.m();
    for (Map.Entry<String, AttributeValue> entry : attributeValueMap.entrySet()) {
      featureFlagMap.put(BalanceSheet.findByAdpName(entry.getKey()), entry.getValue().bool());
    }
    return featureFlagMap;
  }

  @Override
  public EnhancedType<Map<BalanceSheet, Boolean>> type() {
    return EnhancedType.mapOf(BalanceSheet.class, Boolean.class);
  }

  @Override
  public AttributeValueType attributeValueType() {
    return AttributeValueType.M;
  }
}
