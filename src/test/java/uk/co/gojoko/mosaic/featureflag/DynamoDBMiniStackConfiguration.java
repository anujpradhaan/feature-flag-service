package uk.co.gojoko.mosaic.featureflag;

import jakarta.annotation.PostConstruct;
import java.net.URI;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Primary;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.GenericContainer;
import org.testcontainers.containers.wait.strategy.Wait;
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
public class DynamoDBMiniStackConfiguration {

  private static final int MINISTACK_PORT = 4566;
  private static final String REGION = "us-east-1";
  private static final String ACCESS_KEY = "test";
  private static final String SECRET_KEY = "test";

  @Container
  public static GenericContainer<?> miniStackContainer =
      new GenericContainer<>(DockerImageName.parse("ministackorg/ministack"))
          .withExposedPorts(MINISTACK_PORT)
          .waitingFor(Wait.forListeningPort());

  private static URI getEndpoint() {
    return URI.create(
        "http://"
            + miniStackContainer.getHost()
            + ":"
            + miniStackContainer.getMappedPort(MINISTACK_PORT));
  }

  @PostConstruct
  void init() {
    miniStackContainer.start();
    log.info(
        "started ministack container with endpoint=[{}] REGION=[{}]",
        getEndpoint(),
        REGION);
  }

  @DynamicPropertySource
  public static void overrideProperties(DynamicPropertyRegistry registry) {
    registry.add("amazon.dynamodb.endpoint", DynamoDBMiniStackConfiguration::getEndpoint);
    registry.add("spring.cloud.aws.region.static", () -> REGION);
    registry.add("spring.cloud.aws.credentials.access-key", () -> ACCESS_KEY);
    registry.add("spring.cloud.aws.credentials.secret-key", () -> SECRET_KEY);
  }

  @Bean
  @Primary
  public DynamoDbClient getMiniStackDynamoDbClient() {
    return DynamoDbClient.builder()
        .endpointOverride(getEndpoint())
        .credentialsProvider(
            StaticCredentialsProvider.create(AwsBasicCredentials.create(ACCESS_KEY, SECRET_KEY)))
        .region(Region.of(REGION))
        .build();
  }

  @Bean
  @Primary
  public DynamoDbEnhancedClient getMiniStackDynamoDbEnhancedClient() {
    var enhancedClient =
        DynamoDbEnhancedClient.builder().dynamoDbClient(getMiniStackDynamoDbClient()).build();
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
