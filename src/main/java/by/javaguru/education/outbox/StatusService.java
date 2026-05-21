package by.javaguru.education.outbox;

import by.javaguru.education.outbox.repository.OutboxRepository;
import by.javaguru.jdmik17.common.outbox.OutboxStatus;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Slf4j
public class StatusService {

    private final OutboxRepository outboxRepository;

    @Transactional
    public void success(Long id) {
        outboxRepository.updateStatus(id, OutboxStatus.PROCESSED.name());
        log.info("Outbox record with ID: {} was successfully processed", id);
    }

    @Transactional
    public void fail(Long id) {
        outboxRepository.updateStatus(id, OutboxStatus.FAILED.name());
        log.error("Outbox record with ID: {} failed", id);
    }
}
