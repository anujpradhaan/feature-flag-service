package uk.co.gojoko.mosaic.featureflag.repository;

import io.awspring.cloud.dynamodb.DynamoDbTemplate;
import org.springframework.stereotype.Component;
import uk.co.gojoko.mosaic.featureflag.entity.PercentageBasedCounter;

@Component
public class PercentageBasedCounterRepository
    extends DynamoDBCrudRepository<PercentageBasedCounter> {
  public PercentageBasedCounterRepository(DynamoDbTemplate dynamoDbTemplate) {
    super(dynamoDbTemplate);
  }

  public PercentageBasedCounter get(String featureFlagKey) {
    return super.get(featureFlagKey, PercentageBasedCounter.class);
  }

  public void delete(String featureFlagKey) {
    super.delete(featureFlagKey, PercentageBasedCounter.class);
  }
}
