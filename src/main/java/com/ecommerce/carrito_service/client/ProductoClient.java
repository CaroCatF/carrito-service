package com.ecommerce.carrito_service.client;

import com.ecommerce.carrito_service.dto.ProductoResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;

@Component
public class ProductoClient {

    private final WebClient webClient;

    public ProductoClient(WebClient.Builder webClientBuilder,
                          @Value("${producto-service.url}") String productoServiceUrl) {
        this.webClient = webClientBuilder.baseUrl(productoServiceUrl).build();
    }

    public ProductoResponse obtenerProductoPorId(Integer id) {
        try {
            return webClient.get()
                    .uri("/productos/{id}", id)
                    .retrieve()
                    .bodyToMono(ProductoResponse.class)
                    .block();
        } catch (WebClientResponseException e) {
            return null;
        }
    }
}
