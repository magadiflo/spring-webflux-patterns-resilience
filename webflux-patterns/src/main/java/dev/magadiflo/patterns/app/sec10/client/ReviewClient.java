package dev.magadiflo.patterns.app.sec10.client;

import dev.magadiflo.patterns.app.sec10.dto.Review;
import io.github.resilience4j.ratelimiter.annotation.RateLimiter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;
import reactor.core.publisher.Mono;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Slf4j
@Component
public class ReviewClient {

    private final WebClient webClient;
    private final Map<Integer, List<Review>> cache = new ConcurrentHashMap<>(); // BD simulada

    public ReviewClient(@Value("${sec09.review.service}") String baseUrl) {
        this.webClient = WebClient.builder()
                .baseUrl(baseUrl)
                .build();
    }

    @RateLimiter(name = "review-service", fallbackMethod = "getReviewFallback")
    public Mono<List<Review>> getReview(Integer id) {
        return this.webClient
                .get()
                .uri("/{id}", id)
                .retrieve()
                .bodyToFlux(Review.class)
                .collectList()
                .doOnSubscribe(s -> log.info("Consultando review-service, id={}", id))
                .doOnNext(reviews -> {
                    this.cache.put(id, List.copyOf(reviews));
                    log.info("Guardado en caché, id={}, reviews={}, entradasEnCache={}",
                            id, reviews.size(), this.cache.size());
                })
                .onErrorResume(WebClientResponseException.NotFound.class, ex -> {
                    this.cache.remove(id);
                    log.info("Sin reviews (404), id={}", id);
                    return Mono.just(List.of());
                });
    }

    private Mono<List<Review>> getReviewFallback(Integer id, Throwable ex) {
        log.warn("Fallback activado, id={}: {}", id, ex.getMessage());

        return Mono.fromSupplier(() -> {
            List<Review> cachedReviews = this.cache.get(id);
            if (cachedReviews == null) {
                log.warn("Sin datos en caché, id={}", id);
                return List.of();
            }
            log.info("Retornando desde caché, id={}, reviews={}", id, cachedReviews.size());
            return cachedReviews;
        });
    }
}
