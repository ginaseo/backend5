package com.grepp.backend5.kafka.application;

import com.grepp.backend5.kafka.dto.OrderEvent;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

import java.time.Duration;

@Component
@ConditionalOnProperty(prefix = "kafka", name = "enabled", havingValue = "true")
@Slf4j
public class OrderEventListener {
    @KafkaListener(
            topics = "${kafka.topic.async-orders:async-orders}",
            groupId = "${kafka.consumer.group-id:async-sample-group}",
            containerFactory = "asyncOrderKafkaListenerContainerFactory"
    )

    public void handle(OrderEvent event) {
        log.info("handle {}", event.orderId());
        simulateComplexOperation(event);

    }

    private void simulateComplexOperation(OrderEvent event) {
        try {
            Thread.sleep(Duration.ofSeconds(1).toMillis());
            log.info("Completed async pipeline for order {} with {} items", event.orderId(), event.itemSkus().size());
        }catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalArgumentException("Interrupted while handling async order event", e);
        }
    }

}
