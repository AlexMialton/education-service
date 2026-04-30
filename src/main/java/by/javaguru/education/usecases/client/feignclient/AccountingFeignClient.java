package by.javaguru.education.usecases.client.feignclient;

import by.javaguru.education.config.AccountingFeignConfig;
import by.javaguru.education.usecases.client.AccountingClient;
import org.springframework.cloud.openfeign.FeignClient;

@FeignClient(
        name = "accounting-service",
        url = "${remote.accounting-service.base-url:}",
        configuration = AccountingFeignConfig.class)
public interface AccountingFeignClient
        extends AccountingClient {} // Declarative (not imperative) - we only describe how we want our client
    // to be and what we need, the implementation is done automatically
    // Feign Client uses proxies, that's why it could be to slow for a high-loaded system.
    // In this case RestClient or WebClient could be used
