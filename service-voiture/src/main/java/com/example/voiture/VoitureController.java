package com.example.voiture;

import java.util.Map;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/cars")
public class VoitureController {
    private static final Map<Long, Car> CARS = Map.of(
            1L, new Car(10L, "Toyota", "Yaris", 1L),
            2L, new Car(11L, "Renault", "Clio", 2L));
    private final long delayMs;

    public VoitureController(@Value("${cars.delay-ms:0}") long delayMs) {
        this.delayMs = delayMs;
    }

    @GetMapping("/byClient/{clientId}")
    public Car byClient(@PathVariable long clientId) throws InterruptedException {
        if (delayMs > 0) Thread.sleep(delayMs);
        Car car = CARS.get(clientId);
        if (car == null) throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Aucune voiture pour ce client");
        return car;
    }

    public record Car(Long id, String marque, String modele, Long clientId) {}
}
