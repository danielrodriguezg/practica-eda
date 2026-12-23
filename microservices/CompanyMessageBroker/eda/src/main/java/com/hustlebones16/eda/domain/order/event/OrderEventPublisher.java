package com.hustlebones16.eda.domain.order.event;

import com.hustlebones16.eda.domain.outbox.entity.OutboxEvent;
import com.hustlebones16.eda.domain.outbox.repository.OutboxEventRepository;
import org.springframework.cloud.stream.function.StreamBridge;
import org.springframework.kafka.support.KafkaHeaders;
import org.springframework.messaging.support.MessageBuilder;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;

/** PRODUCER: lee los eventos pendientes del outbox y los envía al binding "output" (orders-topic). */
@Component
public class OrderEventPublisher {
    private final OutboxEventRepository outboxEventRepository;
    private final StreamBridge streamBridge;

    public OrderEventPublisher(OutboxEventRepository outboxEventRepository, StreamBridge streamBridge){
        this.outboxEventRepository = outboxEventRepository;
        this.streamBridge = streamBridge;
    }

    // shortcut: con varias instancias se duplican envíos, usar SELECT ... FOR UPDATE SKIP LOCKED si se escala
    @Scheduled(fixedDelay = 1000)
    public void publishPendingEvents(){
        for (OutboxEvent event : outboxEventRepository.findTop100ByOrderById()) {
            // La key manda los eventos de una misma orden a la misma partición, así llegan en orden
            streamBridge.send("output", MessageBuilder.withPayload(event.getPayload())
                    .setHeader(KafkaHeaders.KEY, event.getAggregateId().getBytes(StandardCharsets.UTF_8))
                    .build());
            // Si Kafka falla, send lanza excepción (sync: true), no se borra y se reintenta
            outboxEventRepository.deleteById(event.getId());
        }
    }
}
