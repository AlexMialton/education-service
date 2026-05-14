package by.javaguru.education.kafka.properties;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties("app.kafka-topics")
@Getter
@Setter
public class BaseTopicProperties {

    private String name;
    private Integer partitions;
    private Integer replicas;
    private String minInSyncReplicas;
}
