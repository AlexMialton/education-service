package by.javaguru.education.usecases.service;

import by.javaguru.jdmik17.common.resources.ResourcesCheckCommand;
import by.javaguru.jdmik17.common.resources.ResourcesCheckEvent;

public interface ResourcesService {

    void checkResources(ResourcesCheckCommand command);

    void processResourcesEvent(ResourcesCheckEvent event);
}
