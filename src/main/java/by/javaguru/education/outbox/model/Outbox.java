package by.javaguru.education.outbox.model;

import by.javaguru.jdmik17.common.ServiceName;
import by.javaguru.jdmik17.common.outbox.OutboxStatus;
import jakarta.persistence.*;
import java.time.Instant;
import lombok.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

@Builder
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@Entity
public class Outbox {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "request_id", nullable = false)
    private Long requestId;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(nullable = false, columnDefinition = "jsonb")
    private String payload;

    @Enumerated(EnumType.STRING)
    @Column(name = "target_service_type", nullable = false)
    private ServiceName targetServiceType;

    @Enumerated(EnumType.STRING)
    @Column(name = "source_service_type", nullable = false)
    private ServiceName sourceServiceType;

    @Column(name = "status_change_time", nullable = false)
    private Instant statusChangeTime;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private OutboxStatus status;

    @Column(name = "fail_count", nullable = false)
    private Integer failCount;

    @Column(name = "trace_id", nullable = false)
    private String traceId;

    @Column(name = "span_id", nullable = false)
    private String spanId;
}
