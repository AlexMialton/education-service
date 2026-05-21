package by.javaguru.education.outbox.scheduler;

import by.javaguru.education.outbox.OutboxService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.javacrumbs.shedlock.spring.annotation.SchedulerLock;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Slf4j
@RequiredArgsConstructor
@Component
public class OutboxScheduler {

    private final OutboxService outboxService;

    @Scheduled(fixedRate = 10000)
    public void processNew() {

        outboxService.processNew();
        log.info("Started processing new outbox records");
    }

    @Scheduled(fixedRate = 300000)
    @SchedulerLock(
            name = "OutboxProcessing",
            lockAtMostFor = "10s", // If the server crashes, unlock after 10s
            lockAtLeastFor = "1s") // Keep locked for at least 1s to prevent other nodes from picking it up
    public void processFailedAndPending() {
        outboxService.processFailedAndPending();
        log.info("Started processing failed outbox records");
    }
}
