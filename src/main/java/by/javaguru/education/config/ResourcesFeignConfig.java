package by.javaguru.education.config;

import by.javaguru.education.api.exception.resources.ResourcesBadRequestException;
import by.javaguru.education.api.exception.resources.ResourcesNotFoundException;
import by.javaguru.education.api.exception.resources.ResourcesServerException;
import by.javaguru.education.api.exception.resources.ResourcesUnexpectedException;
import feign.codec.ErrorDecoder;
import org.springframework.context.annotation.Bean;

public class ResourcesFeignConfig {
    @Bean
    public ErrorDecoder errorDecoder() {
        return new BaseFeignErrorDecoder(
                "resources-service",
                ResourcesBadRequestException::new,
                ResourcesNotFoundException::new,
                ResourcesServerException::new,
                ResourcesUnexpectedException::new);
    }
}
