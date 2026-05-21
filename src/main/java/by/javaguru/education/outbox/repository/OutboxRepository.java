package by.javaguru.education.outbox.repository;

import by.javaguru.education.outbox.model.Outbox;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

public interface OutboxRepository extends JpaRepository<Outbox, Long> {

    @Transactional
    @Modifying
    @Query(value = """
    UPDATE outbox
    SET status = 'PENDING',
        status_change_time = NOW()
    WHERE id IN (
        SELECT id FROM outbox
        WHERE status = 'NEW'
        LIMIT :limit
        FOR UPDATE SKIP LOCKED
    )
    RETURNING *
   """, nativeQuery = true)
    List<Outbox> updateToPending(@Param("limit") int limit);

    @Modifying(clearAutomatically = true)
    @Query(value = """
        UPDATE outbox
    SET status_change_time = NOW(),
           status = CASE
            WHEN :newStatus = 'FAILED' AND fail_count > 5 THEN 'WRONG'
            ELSE :newStatus
        END,
        fail_count = CASE
            WHEN :newStatus = 'FAILED' THEN fail_count + 1
            ELSE fail_count
        END
    WHERE id = :id
   """, nativeQuery = true)
    void updateStatus(@Param("id") Long id, @Param("newStatus") String newStatus);

    @Query(value = """
        SELECT * FROM outbox
        WHERE (status = 'PENDING' AND status_change_time < NOW() - INTERVAL '10 MINUTE') OR status = 'FAILED'
        LIMIT :limit
        """, nativeQuery = true)
    List<Outbox> findPendingAndFailed(@Param("limit") int limit);
}
