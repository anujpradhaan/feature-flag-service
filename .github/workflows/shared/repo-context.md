## Repository Context: `feature-flag-service`

- **Stack:** Java 21 (Spring Boot 4.2.0), AWS SDK v2 DynamoDB Enhanced Client, MapStruct, Lombok, Log4j2, JUnit 5/6, AssertJ, Testcontainers (MiniStack DynamoDB).
- **Package Root:** `uk.co.gojoko.mosaic.featureflag`
  - `controller/` — `FeatureFlagController` (`/v0/feature-flag`)
  - `model/` — Local API request/response DTOs (`FeatureFlag`, `FeatureFlagCheckRequest`, `FeatureFlagResponse`, `UpdateFeatureFlagRequest`, `Filter`, `SearchFilter`, `DeviceFilter`, `MobileAppFilter`, `Device`, `Location`, `MobileApp`)
  - `exception/` — `BadRequestException`, `ConflictException`, `NotFoundException` (`@ResponseStatus`)
  - `service/` — `FeatureFlagService`
  - `strategy/` — `FeatureStrategy`, `FeatureToggleStrategy`, `PercentageBasedRolloutStrategy`
  - `rules/` — `FilterRuleManager`, `DeviceFilterRule`, `LocationFilterRule`, `MobileAppFilterRule`
  - `repository/` & `entity/` — DynamoDB repositories and table entities (`FeatureFlag`, `EnabledFeatureFlagCounter`, `PercentageBasedCounter`, `PercentageBasedRollout`)
  - `mapper/` & `converter/` — MapStruct mappers and DynamoDB attribute converters
  - `config/` — `DynamoDBConfig`, `DynamoDbProperties`
- **Tests:** `src/test/java/uk/co/gojoko/mosaic/featureflag/` uses `IntegrationTest` + `DynamoDBMiniStackConfiguration` (MiniStack DynamoDB container) and unit tests.
- **Verification:** When `pom.xml` is present, run `mvn -B test` before finalizing code changes. Never hardcode or commit secrets.
