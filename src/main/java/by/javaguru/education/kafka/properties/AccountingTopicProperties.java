package by.javaguru.education.kafka.properties;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Configuration
@ConfigurationProperties("app.kafka-topics.accounting-topic")
public class AccountingTopicProperties extends BaseTopicProperties {}
