package uk.co.gojoko.mosaic.featureflag.entity;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbBean;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbPartitionKey;

@DynamoDbBean
@Setter
@Getter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class PercentageBasedRollout {

  @NotBlank @EqualsAndHashCode.Include private String featureFlagKey;

  @NotNull private Double percentageValue;

  @DynamoDbPartitionKey
  public String getFeatureFlagKey() {
    return featureFlagKey;
  }
}
