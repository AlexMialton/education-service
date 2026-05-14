package by.javaguru.education.kafka.producer;

import by.javaguru.jdmik17.common.notification.NotificationCommand;
import io.micrometer.core.instrument.MeterRegistry;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Component
public class NotificationProducer extends BaseProducer<NotificationCommand> {

    @Value("${app.kafka-topics.notification-topic.name}")
    private String topicName;

    public NotificationProducer(KafkaTemplate<String, Object> kafkaTemplate, MeterRegistry meterRegistry) {
        super(kafkaTemplate, meterRegistry);
    }

    @Override
    public String getTopicName() {
        return topicName;
    }

    @Override
    public String getCommandLabel() {
        return "Notification command";
    }
}
