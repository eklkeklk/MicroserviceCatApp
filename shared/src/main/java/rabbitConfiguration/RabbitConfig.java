package rabbitConfiguration;

import org.springframework.amqp.core.*;
import org.springframework.amqp.rabbit.connection.CachingConnectionFactory;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitConfig {

    @Bean
    public ConnectionFactory connectionFactory(
            @Value("${spring.rabbitmq.host}") String host,
            @Value("${spring.rabbitmq.port}") int port,
            @Value("${spring.rabbitmq.username}") String username,
            @Value("${spring.rabbitmq.password}") String password) {

        System.out.println("Connecting to RabbitMQ at: " + host + ":" + port);
        CachingConnectionFactory factory = new CachingConnectionFactory();
        factory.setHost(host);
        factory.setPort(port);
        factory.setUsername(username);
        factory.setPassword(password);
        factory.setPublisherConfirmType(CachingConnectionFactory.ConfirmType.CORRELATED);
        factory.setPublisherReturns(true);
        return factory;
    }

    @Bean
    public RabbitTemplate rabbitTemplate(ConnectionFactory connectionFactory) {
        RabbitTemplate template = new RabbitTemplate(connectionFactory);
        template.setMessageConverter(jsonMessageConverter());

        return template;
    }


    @Bean
    public Jackson2JsonMessageConverter jsonMessageConverter() {
        return new Jackson2JsonMessageConverter();
    }

    @Bean
    public Queue ownerAddQueue() {
        return new Queue("ownerAddQueue");
    }

    @Bean
    public Queue ownerUpdateQueue() {
        return new Queue("ownerUpdateQueue");
    }

    @Bean
    public Queue ownerAddCatQueue() {
        return new Queue("ownerAddCatQueue");
    }

    @Bean
    public Queue ownerDeleteCatQueue() {
        return new Queue("ownerDeleteCatQueue");
    }

    @Bean
    public Queue ownerDeleteQueue() {
        return new Queue("ownerDeleteQueue");
    }

    @Bean
    public Queue deleteAllOwnersQueue() {
        return new Queue("deleteAllOwnersQueue");
    }

    @Bean
    public Queue catAddQueue() {
        System.out.println("Creating queue: catAddQueue");
        return new Queue("catAddQueue");
    }

    @Bean
    public Queue catUpdateQueue() {
        return new Queue("catUpdateQueue");
    }

    @Bean
    public Queue catAddFriendQueue() {
        return new Queue("catAddFriendQueue");
    }

    @Bean
    public Queue catUnfriendQueue() {
        return new Queue("catUnfriendQueue");
    }

    @Bean
    public Queue catDeleteQueue() {
        return new Queue("catDeleteQueue");
    }

    @Bean
    public Queue deleteAllCatsQueue() {
        return new Queue("deleteAllCatsQueue");
    }

    @Bean
    public Queue catVerificationQueue() {
        return new Queue("catVerificationQueue");
    }

    @Bean
    public Queue ownerVerificationQueue() {
        return new Queue("ownerVerificationQueue");
    }

}