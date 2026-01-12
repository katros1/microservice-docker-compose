package com.demo.gateway.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class GatewayController {

    private final WebClient userServiceClient;
    private final WebClient productServiceClient;

    @GetMapping("/users")
    public Flux<Object> getAllUsers() {
        return userServiceClient.get()
                .uri("/users")
                .retrieve()
                .bodyToFlux(Object.class);
    }

    @GetMapping("/users/{id}")
    public Mono<Object> getUserById(@PathVariable Long id) {
        return userServiceClient.get()
                .uri("/users/{id}", id)
                .retrieve()
                .bodyToMono(Object.class);
    }

    @PostMapping("/users")
    public Mono<Object> createUser(@RequestBody Object user) {
        return userServiceClient.post()
                .uri("/users")
                .bodyValue(user)
                .retrieve()
                .bodyToMono(Object.class);
    }

    @GetMapping("/products")
    public Flux<Object> getAllProducts() {
        return productServiceClient.get()
                .uri("/products")
                .retrieve()
                .bodyToFlux(Object.class);
    }

    @GetMapping("/products/{id}")
    public Mono<Object> getProductById(@PathVariable Long id) {
        return productServiceClient.get()
                .uri("/products/{id}", id)
                .retrieve()
                .bodyToMono(Object.class);
    }

    @PostMapping("/products")
    public Mono<Object> createProduct(@RequestBody Object product) {
        return productServiceClient.post()
                .uri("/products")
                .bodyValue(product)
                .retrieve()
                .bodyToMono(Object.class);
    }

    @GetMapping("/health")
    public Mono<String> health() {
        return Mono.just("API Gateway is running!");
    }
}
