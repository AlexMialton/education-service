package by.javaguru.education.config;

import by.javaguru.education.api.exception.accounting.AccountingBadRequestException;
import by.javaguru.education.api.exception.accounting.AccountingNotFoundException;
import by.javaguru.education.api.exception.accounting.AccountingServerException;
import by.javaguru.education.api.exception.accounting.AccountingUnexpectedException;
import feign.codec.ErrorDecoder;
import org.springframework.context.annotation.Bean;

public class AccountingFeignConfig {
    @Bean
    public ErrorDecoder errorDecoder() {
        return new BaseFeignErrorDecoder(
                "accounting-service",
                AccountingBadRequestException::new,
                AccountingNotFoundException::new,
                AccountingServerException::new,
                AccountingUnexpectedException::new);
    }
}
