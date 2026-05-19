package annotations;

import by.javaguru.education.kafka.config.KafkaConfig;
import by.javaguru.education.kafka.properties.*;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import org.springframework.boot.autoconfigure.context.PropertyPlaceholderAutoConfiguration;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.boot.kafka.autoconfigure.KafkaAutoConfiguration;
import org.springframework.boot.test.context.ConfigDataApplicationContextInitializer;
import org.springframework.kafka.test.context.EmbeddedKafka;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.junit.jupiter.SpringJUnitConfig;

@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
@ActiveProfiles("test")
@EmbeddedKafka
@SpringJUnitConfig
@EnableConfigurationProperties({
    EducationTopicProperties.class,
    AccountingTopicProperties.class,
    ResourcesTopicProperties.class,
    NotificationTopicProperties.class
})
@DirtiesContext // create a new context for each test method
@ContextConfiguration(
        classes = {KafkaAutoConfiguration.class, KafkaConfig.class, PropertyPlaceholderAutoConfiguration.class},
        initializers = ConfigDataApplicationContextInitializer.class)
@TestPropertySource(properties = {"spring.cloud.config.enabled=false", "spring.config.import=optional:configserver:"})
public @interface KafkaIntegrationTest {}
