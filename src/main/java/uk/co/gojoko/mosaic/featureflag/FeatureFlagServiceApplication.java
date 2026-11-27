package uk.co.gojoko.mosaic.featureflag;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;
import org.springframework.context.annotation.Import;
import uk.co.gojoko.mosaic.framework.restcommon.RestCommonConfiguration;

@SpringBootApplication
@ConfigurationPropertiesScan
@Import(RestCommonConfiguration.class)
public class FeatureFlagServiceApplication {

  public static void main(String[] args) {
    SpringApplication.run(FeatureFlagServiceApplication.class, args);
  }
}
