package by.javaguru.education.usecases.service.impl;

import by.javaguru.education.kafka.producer.BaseProducer;
import by.javaguru.education.usecases.service.NotificationService;
import by.javaguru.jdmik17.common.notification.NotificationCommand;
import by.javaguru.jdmik17.common.util.KafkaKeyUtils;
import java.util.Locale;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class NotificationServiceImpl implements NotificationService {

    private final BaseProducer<NotificationCommand> notificationProducer;

    @Override
    public void sendNotificationCommand(NotificationCommand command) {

        String messageId =
                KafkaKeyUtils.buildKey(command.requestId(), command.type().toLowerCase(Locale.ROOT));

        notificationProducer.sendCommand(messageId, command);
        log.debug("Notification command sent: {}", command);
    }
}
