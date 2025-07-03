package com.archpatterns.cart.client;

import com.archpatterns.cart.dto.Listdata;
import com.archpatterns.cart.service.CartService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Component;

@Component
@Slf4j
@RequiredArgsConstructor
public class Consumer {

    private final CartService cartService;

    @RabbitListener(queues = { "${cart-manager.checkout.confirmCheckout.queue.name}"})
    public void receiveWalletResponse(@Payload Listdata listdata) {
        log.info("Mensaje recibido");
        try {
            cartService.confirmCheckout(listdata);
        } catch (Exception e) {
            log.error("Error confirmando el checkout: ", e);
        }
    }

    @RabbitListener(queues = { "${cart-manager.checkout.rejectCheckout.queue.name}"})
    public void receiveRejectedResponse(@Payload Listdata listdata) {
        log.info("Mensaje JSON recibido");
        try {
            cartService.rejectCheckout(listdata);
        } catch (Exception e) {
            log.error("Error rechazanco el checkout: ", e);
        }
    }
}
