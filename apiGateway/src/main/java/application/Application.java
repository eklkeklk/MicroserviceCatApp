package application;

import org.springframework.amqp.rabbit.annotation.EnableRabbit;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import webClient.configuration.CatWebClientConfig;
import webClient.configuration.OwnerWebClientConfig;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Import;
import rabbitConfiguration.RabbitConfig;
import security.SecurityConfiguration;

@Import({
        SecurityConfiguration.class,
        RabbitConfig.class,
        CatWebClientConfig.class,
        OwnerWebClientConfig.class
})
@ComponentScan({"controllers", "services", "dataAccess", "security", "webClient.configuration", "webClient"})
@EnableJpaRepositories("dataAccess.repositories")
@EntityScan("dataAccess.models")
@SpringBootApplication
public class Application {

    public static void main(String[] args) {
        SpringApplication.run(Application.class, args);
    }
}
