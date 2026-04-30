package by.javaguru.education.usecases.service.impl;

import by.javaguru.education.api.exception.EducationRequestNotFoundException;
import by.javaguru.education.persistence.model.EducationRequest;
import by.javaguru.education.persistence.repository.EducationRepository;
import by.javaguru.education.usecases.service.EducationPersistenceService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class EducationPersistenceServiceImpl implements EducationPersistenceService {

    private final EducationRepository repository;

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
