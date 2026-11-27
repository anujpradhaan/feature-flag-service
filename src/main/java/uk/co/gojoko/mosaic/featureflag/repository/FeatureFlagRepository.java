package uk.co.gojoko.mosaic.featureflag.repository;

import io.awspring.cloud.dynamodb.DynamoDbTemplate;
import org.springframework.stereotype.Component;
import uk.co.gojoko.mosaic.featureflag.entity.FeatureFlag;

@Component
public class FeatureFlagRepository extends DynamoDBCrudRepository<FeatureFlag> {
  public FeatureFlagRepository(DynamoDbTemplate dynamoDbTemplate) {
    super(dynamoDbTemplate);
  }

  public FeatureFlag get(String featureFlagKey) {
    return super.get(featureFlagKey, FeatureFlag.class);
  }

  public void delete(String featureFlagKey) {
    super.delete(featureFlagKey, FeatureFlag.class);
  }
}
