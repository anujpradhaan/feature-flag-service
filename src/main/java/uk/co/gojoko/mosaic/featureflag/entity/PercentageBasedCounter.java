package uk.co.gojoko.mosaic.featureflag.entity;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import software.amazon.awssdk.enhanced.dynamodb.extensions.annotations.DynamoDbAtomicCounter;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbBean;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbPartitionKey;

@DynamoDbBean
@Setter
@Getter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class PercentageBasedCounter {

  @NotBlank @EqualsAndHashCode.Include private String featureFlagKey;

  private Long counter;

  @DynamoDbPartitionKey
  public String getFeatureFlagKey() {
    return featureFlagKey;
  }

  @DynamoDbAtomicCounter(startValue = 0)
  public Long getCounter() {
    return counter;
  }
}
