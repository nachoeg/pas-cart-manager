package com.archpatterns.cart.client;

import com.archpatterns.cart.dto.TransactionRequest;
import com.archpatterns.cart.dto.ErrorDto;
import com.archpatterns.cart.exceptions.CartException;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;
import org.springframework.http.HttpStatus;

@Component
@RequiredArgsConstructor
public class WalletClient {

    private final RestTemplate restTemplate;

    @Value("${wallet.service.url}")
    private String walletServiceUrl;

    public void withdraw(Long userId, Double amount) throws CartException {
        String url = walletServiceUrl + "/" + userId + "/withdraw";
        TransactionRequest request = new TransactionRequest(amount);

        try {
            ResponseEntity<Void> response = restTemplate.postForEntity(url, request, Void.class);
            if (!response.getStatusCode().is2xxSuccessful()) {
                throw new CartException(ErrorDto.builder()
                        .code(HttpStatus.BAD_REQUEST.value())
                        .message("No se pudo debitar saldo de la billetera")
                        .build());
            }
        } catch (Exception e) {
            throw new CartException(ErrorDto.builder()
                    .code(HttpStatus.BAD_REQUEST.value())
                    .message("Error al comunicarse con WalletService")
                    .build());
        }
    }

    public void deposit(Long userId, Double amount) throws CartException {
        String url = walletServiceUrl + "/" + userId + "/deposit";
        TransactionRequest request = new TransactionRequest(amount);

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
