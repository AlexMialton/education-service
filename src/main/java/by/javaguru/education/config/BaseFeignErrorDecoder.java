package by.javaguru.education.config;

import feign.Response;
import feign.codec.ErrorDecoder;
import java.util.Optional;
import java.util.function.Function;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;

@Slf4j
class BaseFeignErrorDecoder
        implements ErrorDecoder { // For exception-handling - to wrap feign-exceptions in my custom exceptions

    private final String serviceName;

    private final Function<String, RuntimeException> badRequest;
    private final Function<String, RuntimeException> notFound;
    private final Function<String, RuntimeException> serverError;
    private final Function<String, RuntimeException> unexpected;

    BaseFeignErrorDecoder(
            String serviceName,
            Function<String, RuntimeException> badRequest,
            Function<String, RuntimeException> notFound,
            Function<String, RuntimeException> serverError,
            Function<String, RuntimeException> unexpected) {
        this.serviceName = serviceName;

        this.badRequest = badRequest;
        this.notFound = notFound;
        this.serverError = serverError;
        this.unexpected = unexpected;
    }

    @Override
    public Exception decode(String methodKey, Response response) {
        int statusCode = response.status();
        log.warn("Feign call to {} failed with status: {}", serviceName, statusCode);

        return Optional.ofNullable(HttpStatus.resolve(statusCode))
                .map(status -> switch (status) {
                    case BAD_REQUEST -> badRequest.apply("Invalid data");
                    case NOT_FOUND -> notFound.apply("Required dependency not found");
                    case HttpStatus s when s.is5xxServerError() -> serverError.apply("Service temporarily unavailable");
                    default -> unexpected.apply("Unexpected error from " + serviceName + ": " + status);
                })
                .orElseGet(() -> unexpected.apply("Unknown HTTP status: " + statusCode));
    }
}
