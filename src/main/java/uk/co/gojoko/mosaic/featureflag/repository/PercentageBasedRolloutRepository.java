package uk.co.gojoko.mosaic.featureflag.repository;

import io.awspring.cloud.dynamodb.DynamoDbTemplate;
import java.util.Optional;
import org.springframework.stereotype.Component;
import uk.co.gojoko.mosaic.featureflag.entity.PercentageBasedRollout;

@Component
public class PercentageBasedRolloutRepository
    extends DynamoDBCrudRepository<PercentageBasedRollout> {
  public PercentageBasedRolloutRepository(DynamoDbTemplate dynamoDbTemplate) {
    super(dynamoDbTemplate);
  }

  public Optional<PercentageBasedRollout> get(String featureFlagKey) {
    return Optional.ofNullable(super.get(featureFlagKey, PercentageBasedRollout.class));
  }

  public void delete(String featureFlagKey) {
    super.delete(featureFlagKey, PercentageBasedRollout.class);
  }
}
