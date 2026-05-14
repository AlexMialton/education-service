package by.javaguru.education.kafka.properties;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Configuration
@ConfigurationProperties("app.kafka-topics.education-topic")
public class EducationTopicProperties extends BaseTopicProperties {}
