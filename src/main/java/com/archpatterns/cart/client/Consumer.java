package com.archpatterns.cart.client;

import com.archpatterns.cart.dto.ChoreoData;
import com.archpatterns.cart.exceptions.CartException;
import com.archpatterns.cart.service.CartService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@Slf4j
@RequiredArgsConstructor
public class Consumer {

    private final CartService cartService;

    @RabbitListener(queues = { "${cart-manager.checkout.confirmCheckout.queue.name}"})
    public void receiveWalletResponse(@Payload String messageJson) {
        log.info("Mensaje JSON recibido: {}", messageJson);
        try {
            ObjectMapper mapper = new ObjectMapper();
            List<ChoreoData> choreoDataList = mapper.readValue(
                    messageJson,
                    mapper.getTypeFactory().constructCollectionType(List.class, ChoreoData.class)
            );
            log.info("Deserialización exitosa, procesando confirmCheckout");
            try {
                cartService.confirmCheckout(choreoDataList);
            } catch (CartException e) {
                log.error("Error en lógica de confirmCheckout: {}", e.getMessage(), e);
            }
        } catch (Exception e) {
            log.error("Error deserializing JSON. Mensaje bruto: {}", messageJson, e);
        }
    }

    @RabbitListener(queues = { "${cart-manager.checkout.rejectCheckout.queue.name}"})
    public void receiveRejectedResponse(@Payload String messageJson) {
        log.info("Mensaje JSON recibido: {}", messageJson);
        try {
            ObjectMapper mapper = new ObjectMapper();
            List<ChoreoData> choreoDataList = mapper.readValue(
                    messageJson,
                    mapper.getTypeFactory().constructCollectionType(List.class, ChoreoData.class)
            );
            log.info("Deserializacion exitosa, procesando rejectCheckout");
            try {
                cartService.rejectCheckout(choreoDataList);
            } catch (CartException e) {
                log.error("Error en lógica de rejectCheckout: {}", e.getMessage(), e);
            }
        } catch (Exception e) {
            log.error("Error deserializing JSON. Mensaje bruto: {}", messageJson, e);
        }
    }
}
