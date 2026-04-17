package by.javaguru.education.usecases.service;

import by.javaguru.education.persistence.model.EducationRequest;

public interface EducationRequestPersistenceService {

    void create(EducationRequest request);

    EducationRequest getEducationRequest(Long id);
}
