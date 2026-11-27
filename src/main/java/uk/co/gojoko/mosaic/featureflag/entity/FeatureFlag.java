package uk.co.gojoko.mosaic.featureflag.entity;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.Instant;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbBean;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbConvertedBy;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbPartitionKey;
import uk.co.gojoko.mosaic.featureflag.converter.FeatureTypeConverter;
import uk.co.gojoko.mosaic.featureflag.types.FeatureType;

@DynamoDbBean
@Setter
@Getter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class FeatureFlag {

  @NotBlank @EqualsAndHashCode.Include private String featureFlagKey;
  private Filter filter;

  @Builder.Default private boolean valid = true;

  @NotNull private FeatureType featureType;

  private Instant expiryAt;

  @Builder.Default private boolean defaultDecisionWhenExpired = false;
  @Builder.Default private boolean overrideDecision = false;
  @Builder.Default private boolean overrideValue = false;

  @CreatedDate private Instant createdAt;

  @LastModifiedDate private Instant lastModifiedAt;

  @DynamoDbPartitionKey
  public String getFeatureFlagKey() {
    return featureFlagKey;
  }

  @DynamoDbConvertedBy(FeatureTypeConverter.class)
  public FeatureType getFeatureType() {
    return featureType;
  }
}
