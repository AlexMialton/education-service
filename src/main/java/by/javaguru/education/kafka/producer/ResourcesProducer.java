package by.javaguru.education.kafka.producer;

import by.javaguru.jdmik17.common.resources.ResourcesCheckCommand;
import io.micrometer.core.instrument.MeterRegistry;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Component
public class ResourcesProducer extends BaseProducer<ResourcesCheckCommand> {

    @Value("${app.kafka-topics.resources-topic.name}")
    private String topicName;

    public ResourcesProducer(KafkaTemplate<String, Object> kafkaTemplate, MeterRegistry meterRegistry) {
        super(kafkaTemplate, meterRegistry);
    }

    @Override
    public String getTopicName() {
        return topicName;
    }

    @Override
    public String getCommandLabel() {
        return "Resources check command";
    }
}
