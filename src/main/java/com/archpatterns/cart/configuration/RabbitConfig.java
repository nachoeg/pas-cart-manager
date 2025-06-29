package com.archpatterns.cart.configuration;

import org.springframework.amqp.core.Queue;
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
        return new Queue(checkStockQueueName, true);
    }

    @Bean
    public Queue confirmCheckoutQueue() {
        return new Queue(confirmCheckoutQueueName, true);
    }

    @Bean
    public Queue rejectCheckoutQueue() {
        return new Queue(rejectCheckoutQueueName, true);
    }


}
