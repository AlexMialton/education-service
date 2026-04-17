package by.javaguru.education.persistence.repository;

import by.javaguru.education.persistence.model.EducationRequest;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface EducationRequestRepository extends JpaRepository<EducationRequest, Long> {}
