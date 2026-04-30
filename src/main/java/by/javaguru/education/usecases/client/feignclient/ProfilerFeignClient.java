package by.javaguru.education.usecases.client.feignclient;

import by.javaguru.education.config.ProfilerFeignConfig;
import by.javaguru.education.usecases.client.ProfilerClient;
import org.springframework.cloud.openfeign.FeignClient;

@FeignClient(
        name = "profiler-service",
        url = "${remote.profiler-service.base-url:}",
        configuration = ProfilerFeignConfig.class)
public interface ProfilerFeignClient extends ProfilerClient {}
