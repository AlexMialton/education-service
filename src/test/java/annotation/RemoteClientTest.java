package annotation;

import by.javaguru.education.config.RestTemplateConfig;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.boot.autoconfigure.context.PropertyPlaceholderAutoConfiguration;
import org.springframework.boot.restclient.autoconfigure.RestTemplateAutoConfiguration;
import org.springframework.boot.test.context.ConfigDataApplicationContextInitializer;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.junit.jupiter.SpringExtension;

@Target({ElementType.TYPE})
@Retention(RetentionPolicy.RUNTIME)
@TestPropertySource(
        properties = {
            "spring.config.import=optional:configserver:",
            "spring.cloud.config.enabled=false",
            "eureka.client.enabled=false"
        })
@ContextConfiguration(
        classes = {
            RestTemplateConfig.class,
            RestTemplateAutoConfiguration.class,
            PropertyPlaceholderAutoConfiguration.class
        },
        initializers = {ConfigDataApplicationContextInitializer.class})
@ActiveProfiles("test")
@ExtendWith(SpringExtension.class)
public @interface RemoteClientTest {}
