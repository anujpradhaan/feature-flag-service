package uk.co.gojoko.mosaic.featureflag.config;

import jakarta.validation.constraints.NotBlank;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

@ConfigurationProperties(prefix = "amazon.dynamodb")
@Validated
public record DynamoDbProperties(@NotBlank String endpoint) {}
