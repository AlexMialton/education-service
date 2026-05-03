package by.javaguru.education.config;

import by.javaguru.education.api.exception.profiler.ProfilerBadRequestException;
import by.javaguru.education.api.exception.profiler.ProfilerNotFoundException;
import by.javaguru.education.api.exception.profiler.ProfilerServerException;
import by.javaguru.education.api.exception.profiler.ProfilerUnexpectedException;
import feign.codec.ErrorDecoder;
import org.springframework.context.annotation.Bean;

public class ProfilerFeignConfig {
    @Bean
    public ErrorDecoder errorDecoder() {
        return new BaseFeignErrorDecoder(
                "profiler-service",
                ProfilerBadRequestException::new,
                ProfilerNotFoundException::new,
                ProfilerServerException::new,
                ProfilerUnexpectedException::new);
    }
}
