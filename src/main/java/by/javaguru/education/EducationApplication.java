package by.javaguru.education;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;

@SpringBootApplication
@EnableFeignClients
public class EducationApplication {
    static void main(String[] args) {
        SpringApplication.run(EducationApplication.class, args);
    }
}
