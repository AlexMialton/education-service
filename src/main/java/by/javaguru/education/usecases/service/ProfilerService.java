package by.javaguru.education.usecases.service;

import by.javaguru.jdmik17.common.profiler.ProfilerUpdateEducationEvent;

public interface ProfilerService {

    void processProfilerEvent(ProfilerUpdateEducationEvent event);
}
