package com.archpatterns.cart.client;

import com.archpatterns.cart.dto.DeliveryRequest;
import com.archpatterns.cart.dto.ErrorDto;
import com.archpatterns.cart.exceptions.CartException;
import com.archpatterns.cart.model.CartItem;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;
import org.springframework.http.HttpStatus;
import java.util.List;

@Component
@RequiredArgsConstructor
public class DeliveryClient {

    private final RestTemplate restTemplate;

    @Value("${delivery.service.url}")
    private String deliveryServiceUrl;

    public void createOrders(List<CartItem> items) throws CartException {
        String url = deliveryServiceUrl + "/create";
        DeliveryRequest request = new DeliveryRequest(items);

        try {
            ResponseEntity<Void> response = restTemplate.postForEntity(url, request, Void.class);
            if (!response.getStatusCode().is2xxSuccessful()) {
                throw new CartException(ErrorDto.builder()
                        .code(HttpStatus.BAD_REQUEST.value())
                        .message("No se pudo crear alguna orden")
                        .build());
            }
        } catch (Exception e) {
            throw new CartException(ErrorDto.builder()
                    .code(HttpStatus.BAD_REQUEST.value())
                    .message("Error al comunicarse con DeliveryService")
                    .build());
        }
    }
}
