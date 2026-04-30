package by.javaguru.education.usecases.client.feignclient;

import by.javaguru.education.config.ResourcesFeignConfig;
import by.javaguru.education.usecases.client.ResourcesClient;
import org.springframework.cloud.openfeign.FeignClient;

@FeignClient(
        name = "resources-service",
        url = "${remote.resources-service.base-url:}",
        configuration = ResourcesFeignConfig.class)
public interface ResourcesFeignClient extends ResourcesClient {}
