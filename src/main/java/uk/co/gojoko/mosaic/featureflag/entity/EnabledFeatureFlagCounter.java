package uk.co.gojoko.mosaic.featureflag.entity;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import software.amazon.awssdk.enhanced.dynamodb.extensions.annotations.DynamoDbAtomicCounter;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbBean;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbPartitionKey;

@DynamoDbBean
@Builder
@Data
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class EnabledFeatureFlagCounter {

  @NotBlank @EqualsAndHashCode.Include private String featureFlagKey;
  private int maxEnabledCount;
  private Long currentEnabledCount;

  @DynamoDbPartitionKey
  public String getFeatureFlagKey() {
    return featureFlagKey;
  }

  @DynamoDbAtomicCounter(startValue = 0)
  public Long getCurrentEnabledCount() {
    return currentEnabledCount;
  }
}
