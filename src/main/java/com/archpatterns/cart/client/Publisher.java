package com.archpatterns.cart.client;


import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.amqp.rabbit.annotation.EnableRabbit;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
@EnableRabbit
public class Publisher {

    @Autowired
    private RabbitTemplate rabbitTemplate;

    @Value("${cart-manager.checkout.checkStock.queue.name}")
    private String queueName;

    public void sendMessage(Object message) {
        ObjectMapper mapper = new ObjectMapper();
        try {
            String json = mapper.writeValueAsString(message);
            rabbitTemplate.convertAndSend(queueName, json);
        } catch (JsonProcessingException e) {
            throw new RuntimeException("Error serializando mensaje para RabbitMQ", e);
        }
    }
}
