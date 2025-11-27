package application;

import org.springframework.amqp.rabbit.annotation.EnableRabbit;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Import;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import rabbitConfiguration.RabbitConfig;

@Import({
        RabbitConfig.class
})
@ComponentScan({"controllers", "services", "dataAccess", "security"})
@EnableJpaRepositories("dataAccess.repositories")
@EntityScan("dataAccess.models")
@SpringBootApplication
public class OwnerApplication {

    public static void main(String[] args) {
        SpringApplication.run(OwnerApplication.class, args);
    }
}