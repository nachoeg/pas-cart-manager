package com.archpatterns.cart.client;


import com.archpatterns.cart.dto.Listdata;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.EnableRabbit;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@EnableRabbit
public class Publisher {

    @Autowired
    private RabbitTemplate rabbitTemplate;

    @Value("${cart-manager.checkout.checkStock.queue.name}")
    private String queueName;

    public void sendMessage(Listdata message) {
        log.info("Enviando un mensaje a la cola checkStock: {}", message);
        rabbitTemplate.convertAndSend(queueName, message);
    }
}
