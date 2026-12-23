package com.hustlebones16.eda.domain.order.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.hustlebones16.eda.domain.order.entity.Order;
import com.hustlebones16.eda.domain.order.repository.OrderRepository;
import com.hustlebones16.eda.domain.outbox.entity.OutboxEvent;
import com.hustlebones16.eda.domain.outbox.repository.OutboxEventRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.Map;
import java.util.UUID;

@Service
public class OrderService {
    private final OrderRepository orderRepository;
    private final OutboxEventRepository outboxEventRepository;
    private final ObjectMapper objectMapper;

    public OrderService(OrderRepository orderRepository, OutboxEventRepository outboxEventRepository, ObjectMapper objectMapper){
        this.orderRepository = orderRepository;
        this.outboxEventRepository = outboxEventRepository;
        this.objectMapper = objectMapper;
    }

    /** Guarda la orden y su evento en la misma transacción: o quedan los dos, o ninguno. */
    @Transactional(rollbackFor = Exception.class)
    public Order createOrder(BigDecimal amount) throws JsonProcessingException {
        Order order = orderRepository.save(new Order(null, UUID.randomUUID().toString(), "CREATED", amount));
        String payload = objectMapper.writeValueAsString(
                Map.of("orderId", order.getOrderId(), "status", order.getStatus(), "amount", amount));
        outboxEventRepository.save(new OutboxEvent(null, "Order", order.getOrderId(), "OrderCreated", payload));
        return order;
    }

    /** Cierra la orden una sola vez: un resultado repetido no cambia nada. */
    @Transactional
    public void closeOrder(String orderId, String status){
        Order order = orderRepository.findByOrderId(orderId).orElseThrow();
        if ("CREATED".equals(order.getStatus())) {
            order.setStatus(status);
        }
    }
}
