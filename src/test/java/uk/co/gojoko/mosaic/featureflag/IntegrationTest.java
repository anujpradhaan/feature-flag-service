package uk.co.gojoko.mosaic.featureflag;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.testcontainers.junit.jupiter.Testcontainers;

@SpringBootTest
@Testcontainers
@ActiveProfiles("test")
@Import(DynamoDBLocalStackConfiguration.class)
@AutoConfigureMockMvc
public abstract class IntegrationTest {
  @Autowired protected MockMvc mockMvc;
}
