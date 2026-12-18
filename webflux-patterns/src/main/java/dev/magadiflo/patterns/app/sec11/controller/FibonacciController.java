package dev.magadiflo.patterns.app.sec11.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Mono;

@RequiredArgsConstructor
@RestController
@RequestMapping(path = "/api/{version}/sec10/fibonacci", version = "1")
public class FibonacciController {

    @GetMapping(path = "/{input}")
    public Mono<ResponseEntity<Long>> fibonacci(@PathVariable Long input) {
        return Mono.fromSupplier(() -> this.findFibonacci(input))
                .map(ResponseEntity::ok);
    }

    private Long findFibonacci(long input) {
        if (input < 2) {
            return input;
        }
        return findFibonacci(input - 1) + findFibonacci(input - 2);
    }

}
