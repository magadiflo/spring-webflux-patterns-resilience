package dev.magadiflo.patterns.app;

import dev.magadiflo.patterns.app.sec11.dto.Product;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.time.Duration;
import java.time.LocalDateTime;

@Slf4j
@SpringBootTest
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class BulkheadTest {

    private WebClient webClient;

    @BeforeAll
    void beforeAll() {
        this.webClient = WebClient.builder()
                .baseUrl("http://localhost:8080")
                .build();
    }

    @Test
    void concurrentUsersTest() {
        // Flux.merge(...), se subscribirá a todos los publishers al mismo tiempo. Es decir, la ejecución se realizará
        // en paralelo
        StepVerifier.create(Flux.merge(this.findRequests(), this.productRequests()))
                .verifyComplete();
    }

    // Recordemos que el flatMap hace una ejecución en paralelo, por lo que enviará las request en paralelo
    private Mono<Void> findRequests() {
        return Flux.range(1, 40)
                .flatMap(value -> this.webClient
                        .get()
                        .uri("/api/v1/sec10/fibonacci/46")
                        .retrieve()
                        .bodyToMono(Long.class)
                )
                .doOnNext(this::print)
                .then();
    }

    // Enviando requests en paralelo
    private Mono<Void> productRequests() {
        return Mono.delay(Duration.ofMillis(100)) // Intencionalmente retrasamos la ejecución
                .thenMany(Flux.range(1, 40))
                .flatMap(value -> this.webClient
                        .get()
                        .uri("/api/v1/sec10/products/1")
                        .retrieve()
                        .bodyToMono(Product.class)
                )
                .map(Product::category)
                .doOnNext(this::print)
                .then();
    }

    private void print(Object o) {
        log.info("{}: {}", LocalDateTime.now(), o);
    }
}
