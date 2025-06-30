package com.archpatterns.cart.configuration;

import org.springframework.amqp.core.Queue;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitConfig {

    @Value("${cart-manager.checkout.checkStock.queue.name}")
    private String checkStockQueueName;

    @Value("${cart-manager.checkout.confirmCheckout.queue.name}")
    private String confirmCheckoutQueueName;

    @Value("${cart-manager.checkout.rejectCheckout.queue.name}")
    private String rejectCheckoutQueueName;

    @Bean
    public Queue checkStockQueue() {
        return new Queue(checkStockQueueName);
    }

    @Bean
    public Queue confirmCheckoutQueue() {
        return new Queue(confirmCheckoutQueueName);
    }

    @Bean
    public Queue rejectCheckoutQueue() {
        return new Queue(rejectCheckoutQueueName);
    }

    @Bean
    public Jackson2JsonMessageConverter jackson2JsonMessageConverter() {
        return new Jackson2JsonMessageConverter();
    }

    @Bean
    public RabbitTemplate rabbitTemplate(ConnectionFactory connectionFactory,
                                         Jackson2JsonMessageConverter messageConverter) {
        RabbitTemplate template = new RabbitTemplate(connectionFactory);
        template.setMessageConverter(messageConverter);
        return template;
    }

}
