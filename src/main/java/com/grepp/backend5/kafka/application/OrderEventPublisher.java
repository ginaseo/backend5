package com.grepp.backend5.kafka.application;

import com.grepp.backend5.kafka.dto.OrderDispatchResult;
import com.grepp.backend5.kafka.dto.OrderEvent;
import com.grepp.backend5.kafka.dto.OrderRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.clients.producer.RecordMetadata;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import java.time.Clock;
import java.time.Instant;
import java.util.concurrent.CompletableFuture;

@Service
@ConditionalOnProperty(prefix = "kafka", name = "enabled", havingValue = "true")
@RequiredArgsConstructor
@Slf4j
public class OrderEventPublisher {

    private final KafkaTemplate<String, OrderEvent> kafkaTemplate;
    //private final Clock clock;
    @Value("${kafka.topic.async-orders:async-orders}")
    private String topicName;

    public CompletableFuture<OrderDispatchResult> publish(OrderRequest request) {
        OrderEvent event = new OrderEvent(
                request.orderId(),
                request.memberId(),
                request.totalAmount(),
                request.itemSkus(),
                //Instant.now(clock)
                Instant.now()

        );
        CompletableFuture<OrderDispatchResult> future = new CompletableFuture<>();

        kafkaTemplate.send(topicName, event.orderId(), event)
                .whenComplete((result, throwable) -> {
                    if (throwable != null) {
                        log.error("Failed to dispatch async order event {}", event.orderId(), throwable);
                        future.completeExceptionally(throwable);
                        return;
                    }
                    if (result == null) {
                        future.completeExceptionally(new IllegalStateException("Kafka send returned null result"));
                        return;
                    }
                    RecordMetadata metadata = result.getRecordMetadata();
                    log.info("Async order {} dispatched to {}-{}@{}", event.orderId(), metadata.topic(),
                            metadata.partition(), metadata.offset());
                    future.complete(new OrderDispatchResult(
                            event.orderId(),
                            metadata.topic(),
                            metadata.partition(),
                            metadata.offset()
                    ));
                });
        return future;
    }
}
