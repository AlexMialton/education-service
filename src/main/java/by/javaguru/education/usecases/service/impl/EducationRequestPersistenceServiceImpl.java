package by.javaguru.education.usecases.service.impl;

import by.javaguru.education.api.exeption.EducationRequestNotFoundException;
import by.javaguru.education.persistence.model.EducationRequest;
import by.javaguru.education.persistence.repository.EducationRequestRepository;
import by.javaguru.education.usecases.service.EducationRequestPersistenceService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class EducationRequestPersistenceServiceImpl implements EducationRequestPersistenceService {

    private final EducationRequestRepository repository;

    @Override
    public void create(EducationRequest request) {
        repository.save(request);
    }

    @Override
    public EducationRequest getEducationRequest(Long id) {
        return repository.findById(id).orElseThrow(() -> {
            log.warn("Education request with ID {} not found", id);
            return new EducationRequestNotFoundException("Education request not found for ID: " + id);
        });
    }
}
