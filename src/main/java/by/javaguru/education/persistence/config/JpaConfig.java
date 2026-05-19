package by.javaguru.education.persistence.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.orm.jpa.JpaTransactionManager;

@Configuration
public class JpaConfig {

    @Primary
    @Bean
    JpaTransactionManager transactionManager() {
        return new JpaTransactionManager();
    }
}
