package by.javaguru.education.persistence.model;

import by.javaguru.education.persistence.util.RequestStatus;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;
import lombok.*;

@Builder
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@Entity
@Table(name = "education_requests")
public class EducationRequest {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false)
    private String surname;

    @Column(name = "cv_uuid", unique = true, nullable = false)
    private UUID cvUuid;

    @Column(name = "period_from", nullable = false)
    private LocalDate periodFrom;

    @Column(name = "period_to", nullable = false)
    private LocalDate periodTo;

    @Column(nullable = false)
    private BigDecimal budget;

    @JoinColumn(name = "course_name", nullable = false)
    private String courseName;

    private String school;
    private String description;

    @Column(name = "certificate_url")
    private String certificateUrl;

    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    private RequestStatus status;
}
