package com.archpatterns.cart.client;

import com.archpatterns.cart.dto.StockRequest;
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
public class ProductClient {

    private final RestTemplate restTemplate;

    @Value("${product.service.url}")
    private String productServiceUrl;

    public void reserve(List<CartItem> items) throws CartException {
        String url = productServiceUrl + "/reserve";
        StockRequest request = new StockRequest(items);

        try {
            ResponseEntity<Void> response = restTemplate.postForEntity(url, request, Void.class);
            if (!response.getStatusCode().is2xxSuccessful()) {
                throw new CartException(ErrorDto.builder()
                        .code(HttpStatus.BAD_REQUEST.value())
                        .message("No se pudo descontar stock de algun producto")
                        .build());
            }
        } catch (Exception e) {
            throw new CartException(ErrorDto.builder()
                    .code(HttpStatus.BAD_REQUEST.value())
                    .message("Error al comunicarse con ProductService")
                    .build());
        }
    }

    public void release(List<CartItem> items) throws CartException {
        String url = productServiceUrl + "/release";
        StockRequest request = new StockRequest(items);

        try {
            ResponseEntity<Void> response = restTemplate.postForEntity(url, request, Void.class);
            if (!response.getStatusCode().is2xxSuccessful()) {
                throw new CartException(ErrorDto.builder()
                        .code(HttpStatus.BAD_REQUEST.value())
                        .message("No se pudo devolver el saldo")
                        .build());
            }
        } catch (Exception e) {
            throw new CartException(ErrorDto.builder()
                    .code(HttpStatus.BAD_REQUEST.value())
                    .message("Error al comunicarse con WalletService")
                    .build());
        }
    }
}
