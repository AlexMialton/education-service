package by.javaguru.education.kafka.producer;

import by.javaguru.jdmik17.common.accounting.BudgetAllocationCommand;
import io.micrometer.core.instrument.MeterRegistry;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Component
public class AccountingProducer extends BaseProducer<BudgetAllocationCommand> {

    @Value("${app.kafka-topics.accounting-topic.name}")
    private String topicName;

    public AccountingProducer(KafkaTemplate<String, Object> kafkaTemplate, MeterRegistry meterRegistry) {
        super(kafkaTemplate, meterRegistry);
    }

    @Override
    public String getTopicName() {
        return topicName;
    }

    @Override
    public String getCommandLabel() {
        return "Allocate budget command";
    }
}
