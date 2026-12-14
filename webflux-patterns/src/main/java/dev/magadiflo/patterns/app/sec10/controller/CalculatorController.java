package dev.magadiflo.patterns.app.sec10.controller;

import io.github.resilience4j.ratelimiter.annotation.RateLimiter;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Mono;

@Slf4j
@RequiredArgsConstructor
@RestController
@RequestMapping(path = "/api/{version}/sec09/calculators", version = "1")
public class CalculatorController {

    // CPU intensive
    // 5 requests / 20 seconds
    @RateLimiter(name = "calculator-service", fallbackMethod = "doubleInputFallback")
    @GetMapping(path = "/{input}")
    public Mono<ResponseEntity<Integer>> doubleInput(@PathVariable Integer input) {
        return Mono.fromSupplier(() -> input * 2)
                .map(ResponseEntity::ok);
    }

    private Mono<ResponseEntity<Integer>> doubleInputFallback(Integer input, Throwable ex) {
        log.warn("Rate limit exceeded for input {}: {}", input, ex.getMessage());
        return Mono.just(ResponseEntity.status(HttpStatus.TOO_MANY_REQUESTS).build());
    }
}
