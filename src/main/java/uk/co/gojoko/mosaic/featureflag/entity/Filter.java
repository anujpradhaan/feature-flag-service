package uk.co.gojoko.mosaic.featureflag.entity;

import java.util.List;
import java.util.Map;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbBean;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbConvertedBy;
import uk.co.gojoko.mosaic.featureflag.converter.BalanceSheetMapConverter;
import uk.co.gojoko.mosaic.framework.mosaiccommon.domain.BalanceSheet;

@DynamoDbBean
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@EqualsAndHashCode
public class Filter {
  private List<Device> devices;
  private Location location;
  private Map<BalanceSheet, Boolean> balanceSheetMap;
  private MobileApp mobileApp;

  @DynamoDbConvertedBy(BalanceSheetMapConverter.class)
  public Map<BalanceSheet, Boolean> getBalanceSheetMap() {
    return balanceSheetMap;
  }
}
