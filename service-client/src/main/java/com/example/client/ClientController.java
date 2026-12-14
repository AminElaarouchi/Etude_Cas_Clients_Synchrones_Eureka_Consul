package com.example.client;

import java.time.Duration;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.reactive.function.client.WebClient;

@RestController
@RequestMapping("/api/clients")
public class ClientController {
    private static final String URI = "http://service-voiture/api/cars/byClient/{id}";
    private final RestTemplate rest;
    private final CarFeignClient feign;
    private final WebClient webClient;

    public ClientController(RestTemplate rest, CarFeignClient feign, WebClient.Builder builder) {
        this.rest = rest;
        this.feign = feign;
        this.webClient = builder.baseUrl("http://service-voiture").build();
    }

    @GetMapping("/{id}/car/rest")
    public Car rest(@PathVariable long id) {
        return rest.getForObject(URI, Car.class, id);
    }

    @GetMapping("/{id}/car/feign")
    public Car feign(@PathVariable long id) {
        return feign.byClient(id);
    }

    @GetMapping("/{id}/car/webclient")
    public Car webClient(@PathVariable long id) {
        return webClient.get().uri("/api/cars/byClient/{id}", id)
                .retrieve().bodyToMono(Car.class).block(Duration.ofSeconds(5));
    }
}
