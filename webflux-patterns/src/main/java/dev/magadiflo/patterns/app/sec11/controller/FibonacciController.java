package dev.magadiflo.patterns.app.sec11.controller;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Scheduler;
import reactor.core.scheduler.Schedulers;

@Slf4j
@RequiredArgsConstructor
@RestController
@RequestMapping(path = "/api/{version}/sec10/fibonacci", version = "1")
public class FibonacciController {

    //¿Cuántas llamadas paralelas máximas puedes hacer al mismo tiempo?
    private final Scheduler scheduler = Schedulers.newParallel("fibonacci", 6);

    @GetMapping(path = "/{input}")
    public Mono<ResponseEntity<Long>> fibonacci(@PathVariable Long input) {
        return Mono.fromSupplier(() -> this.findFibonacci(input))
                .subscribeOn(this.scheduler)
                .doOnNext(result -> log.info("Hilo de ejecución: {}", Thread.currentThread().getName()))
                .map(ResponseEntity::ok);
    }

    private Long findFibonacci(long input) {
        if (input < 2) {
            return input;
        }
        return findFibonacci(input - 1) + findFibonacci(input - 2);
    }

}
