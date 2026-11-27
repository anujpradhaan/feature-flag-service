package uk.co.gojoko.mosaic.featureflag.repository;

import io.awspring.cloud.dynamodb.DynamoDbTemplate;
import java.util.Optional;
import org.springframework.stereotype.Component;
import uk.co.gojoko.mosaic.featureflag.entity.EnabledFeatureFlagCounter;

@Component
public class EnabledFeatureFlagCounterRepository
    extends DynamoDBCrudRepository<EnabledFeatureFlagCounter> {
  public EnabledFeatureFlagCounterRepository(DynamoDbTemplate dynamoDbTemplate) {
    super(dynamoDbTemplate);
  }

  public Optional<EnabledFeatureFlagCounter> get(String featureFlagKey) {
    return Optional.ofNullable(super.get(featureFlagKey, EnabledFeatureFlagCounter.class));
  }

  public void delete(String featureFlagKey) {
    super.delete(featureFlagKey, EnabledFeatureFlagCounter.class);
  }
}
