package uk.co.gojoko.mosaic.featureflag.config;

import java.net.URI;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import software.amazon.awssdk.services.dynamodb.DynamoDbClient;

@Configuration
@RequiredArgsConstructor
public class DynamoDBConfig {

  private final DynamoDbProperties dynamoDbProperties;

  @Bean
  public DynamoDbClient getDynamoDbClient() {
    return DynamoDbClient.builder()
        .endpointOverride(URI.create(dynamoDbProperties.endpoint()))
        .build();
  }
}
