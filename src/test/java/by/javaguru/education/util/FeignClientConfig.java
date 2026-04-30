package by.javaguru.education.util;

import org.springframework.boot.autoconfigure.ImportAutoConfiguration;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.cloud.openfeign.FeignAutoConfiguration;
import org.springframework.cloud.openfeign.FeignClientBuilder;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Bean;
// Since we are using a custom test slice (@RemoteClientTest), Spring only loads the specific beans and configurations
// we explicitly list.
// It intentionally ignores your main application class and its annotations to keep the test fast.
// Therefore, we must manually "re-enable" the Feign engine inside your test configuration to bridge that gap with
// @EnableFeignClients

@EnableFeignClients("by.javaguru.education.usecases.client.feignclient")
@ImportAutoConfiguration({FeignAutoConfiguration.class})
public class FeignClientConfig {

    @Bean
    public FeignClientBuilder feignClientBuilder(ApplicationContext context) {
        return new FeignClientBuilder(context);
    }
}
