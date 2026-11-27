package uk.co.gojoko.mosaic.featureflag;

import static org.testcontainers.containers.localstack.LocalStackContainer.Service.DYNAMODB;

import jakarta.annotation.PostConstruct;
import java.io.IOException;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Primary;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.localstack.LocalStackContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.utility.DockerImageName;
import software.amazon.awssdk.auth.credentials.AwsBasicCredentials;
import software.amazon.awssdk.auth.credentials.StaticCredentialsProvider;
import software.amazon.awssdk.enhanced.dynamodb.DynamoDbEnhancedClient;
import software.amazon.awssdk.enhanced.dynamodb.TableSchema;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.dynamodb.DynamoDbClient;
import uk.co.gojoko.mosaic.featureflag.entity.EnabledFeatureFlagCounter;
import uk.co.gojoko.mosaic.featureflag.entity.FeatureFlag;
import uk.co.gojoko.mosaic.featureflag.entity.PercentageBasedCounter;
import uk.co.gojoko.mosaic.featureflag.entity.PercentageBasedRollout;

@TestConfiguration
@Testcontainers
@Log4j2
@RequiredArgsConstructor
public class DynamoDBLocalStackConfiguration {
  @Container
  public static LocalStackContainer localStackContainer =
      new LocalStackContainer(DockerImageName.parse("localstack/localstack"))
          .withServices(DYNAMODB);

  @PostConstruct
  void init() throws IOException, InterruptedException {
    localStackContainer.start();
    log.info(
        "started local stack dynamodb container with endpoint=[{}] REGION=[{}]",
        localStackContainer.getEndpoint(),
        localStackContainer.getRegion());
  }

  @DynamicPropertySource
  public void overrideProperties(DynamicPropertyRegistry registry) {
    registry.add("amazon.dynamodb.endpoint", () -> localStackContainer.getEndpoint());
    registry.add("spring.cloud.aws.region.static", () -> localStackContainer.getRegion());
    registry.add(
        "spring.cloud.aws.credentials.access-key", () -> localStackContainer.getAccessKey());
    registry.add(
        "spring.cloud.aws.credentials.secret-key", () -> localStackContainer.getSecretKey());
  }

  @Bean
  @Primary
  public DynamoDbClient getLocalStackDynamoDbClient() {
    return DynamoDbClient.builder()
        .endpointOverride(localStackContainer.getEndpoint())
        .credentialsProvider(
            StaticCredentialsProvider.create(
                AwsBasicCredentials.create(
                    localStackContainer.getAccessKey(), localStackContainer.getSecretKey())))
        .region(Region.of(localStackContainer.getRegion()))
        .build();
  }

  @Bean
  @Primary
  public DynamoDbEnhancedClient getLocalStackDynamoDbEnhancedClient() {
    var enhancedClient =
        DynamoDbEnhancedClient.builder().dynamoDbClient(getLocalStackDynamoDbClient()).build();
    var featureFlagDynamoDbTable =
        enhancedClient.table("mosaic-test-feature_flag", TableSchema.fromBean(FeatureFlag.class));
    featureFlagDynamoDbTable.createTable();

    var enabledFeatureFlagCounterTable =
        enhancedClient.table(
            "mosaic-test-enabled_feature_flag_counter",
            TableSchema.fromBean(EnabledFeatureFlagCounter.class));
    enabledFeatureFlagCounterTable.createTable();

    var percentageBasedCounterTable =
        enhancedClient.table(
            "mosaic-test-percentage_based_counter",
            TableSchema.fromBean(PercentageBasedCounter.class));
    percentageBasedCounterTable.createTable();

    var percentageBasedRolloutTable =
        enhancedClient.table(
            "mosaic-test-percentage_based_rollout",
            TableSchema.fromBean(PercentageBasedRollout.class));
    percentageBasedRolloutTable.createTable();
    return enhancedClient;
  }
}
