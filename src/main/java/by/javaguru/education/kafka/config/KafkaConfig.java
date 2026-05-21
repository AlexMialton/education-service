package by.javaguru.education.kafka.config;

import by.javaguru.education.api.exception.NotFoundException;
import by.javaguru.education.kafka.properties.*;
import by.javaguru.education.kafka.properties.BaseTopicProperties;
import io.micrometer.core.instrument.MeterRegistry;
import java.util.Map;
import org.apache.kafka.clients.admin.NewTopic;
import org.apache.kafka.clients.consumer.ConsumerConfig;
import org.apache.kafka.clients.producer.ProducerConfig;
import org.apache.kafka.common.config.TopicConfig;
import org.apache.kafka.common.serialization.StringDeserializer;
import org.apache.kafka.common.serialization.StringSerializer;
import org.springframework.boot.kafka.autoconfigure.KafkaProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.ConcurrentKafkaListenerContainerFactory;
import org.springframework.kafka.config.TopicBuilder;
import org.springframework.kafka.core.*;
import org.springframework.kafka.listener.DeadLetterPublishingRecoverer;
import org.springframework.kafka.listener.DefaultErrorHandler;
import org.springframework.kafka.support.serializer.ErrorHandlingDeserializer;
import org.springframework.kafka.support.serializer.JacksonJsonDeserializer;
import org.springframework.kafka.support.serializer.JacksonJsonSerializer;
import org.springframework.util.backoff.FixedBackOff;

@Configuration
public class KafkaConfig {

    public static final int BACKOFF_INTERVAL = 500;
    public static final int BACKOFF_ATTEMPTS = 5;

    public static final String DLT_SUFFIX = ".DLT";

    // PRODUCER CONFIGURATION

    @Bean
    ProducerFactory<String, Object> producerFactory(KafkaProperties kafkaProperties, MeterRegistry meterRegistry) {

        var producerProperties = kafkaProperties.buildProducerProperties();

        producerProperties.put(ProducerConfig.KEY_SERIALIZER_CLASS_CONFIG, StringSerializer.class);
        producerProperties.put(ProducerConfig.VALUE_SERIALIZER_CLASS_CONFIG, JacksonJsonSerializer.class);

        var producerFactory = new DefaultKafkaProducerFactory<String, Object>(producerProperties);
        producerFactory.addListener(new MicrometerProducerListener<>(meterRegistry));

        // Transaction id for the producer to register itself in transaction coordinator
        // After we've configured Kafka transactions, we will have more messages in the topic than we actually sent,
        // that's because with each message Kafka sends a Control Record - a special message that contains information
        // about the transaction status (committed or aborted)
        // producerFactory.setTransactionIdPrefix(kafkaProperties.getProducer().getTransactionIdPrefix());

        return producerFactory;
    }

    @Bean
    KafkaTemplate<String, Object> kafkaTemplate(ProducerFactory<String, Object> producerFactory) {
        var kafkaTemplate = new KafkaTemplate<>(producerFactory);
        kafkaTemplate.setObservationEnabled(true); // Enable producer monitoring

        return kafkaTemplate;
    }

    @Bean
    NewTopic educationTopic(EducationTopicProperties topicProperties) {
        return buildTopic(topicProperties, false);
    }

    @Bean
    NewTopic educationDltTopic(EducationTopicProperties topicProperties) {
        return buildTopic(topicProperties, true);
    }

    @Bean
    NewTopic outboxTopic(OutboxTopicProperties topicProperties) {
        return buildTopic(topicProperties, false);
    }

    // CONSUMER CONFIGURATION

    @Bean
    ConsumerFactory<String, Object> consumerFactory(KafkaProperties kafkaProperties) {

        var consumerProperties = kafkaProperties.buildConsumerProperties();

        consumerProperties.put(ConsumerConfig.KEY_DESERIALIZER_CLASS_CONFIG, StringDeserializer.class);
        consumerProperties.put(
                ConsumerConfig.VALUE_DESERIALIZER_CLASS_CONFIG,
                ErrorHandlingDeserializer
                        .class); // ErrorHandlingDeserializer - in case someone sends a wrong message and an error will
        // be thrown
        // without ErrorHandlingDeserializer the message would stay in the topic and cause the error again and again
        consumerProperties.put(ErrorHandlingDeserializer.VALUE_DESERIALIZER_CLASS, JacksonJsonDeserializer.class);

        return new DefaultKafkaConsumerFactory<>(consumerProperties);
    }

    @Bean
    ConcurrentKafkaListenerContainerFactory<String, Object> kafkaListenerContainerFactory(
            ConsumerFactory<String, Object> consumerFactory, DefaultErrorHandler errorHandler) {

        var factory = new ConcurrentKafkaListenerContainerFactory<String, Object>();
        factory.setConsumerFactory(consumerFactory);
        factory.setCommonErrorHandler(errorHandler);
        factory.getContainerProperties().setObservationEnabled(true);

        // Make Kafka listener transaction aware - start transaction before handling the message and commit offset to
        // transaction coordinator
        // factory.getContainerProperties().setKafkaAwareTransactionManager(kafkaTransactionManager);

        return factory;
    }

    @Bean
    DefaultErrorHandler defaultErrorHandler(KafkaTemplate<String, Object> kafkaTemplate) {
        var errorHandler = new DefaultErrorHandler(
                new DeadLetterPublishingRecoverer(kafkaTemplate), new FixedBackOff(BACKOFF_INTERVAL, BACKOFF_ATTEMPTS));

        errorHandler.addNotRetryableExceptions(NotFoundException.class);

        return errorHandler;
    }

    private NewTopic buildTopic(BaseTopicProperties topicProperties, boolean isDlt) {
        String name = isDlt ? topicProperties.getName() + DLT_SUFFIX : topicProperties.getName();

        return TopicBuilder.name(name)
                .partitions(topicProperties.getPartitions())
                .replicas(topicProperties.getReplicas())
                .configs(Map.of(TopicConfig.MIN_IN_SYNC_REPLICAS_CONFIG, topicProperties.getMinInSyncReplicas()))
                .build();
    }
}
