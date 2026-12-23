package com.hustlebones16.eda.domain.order.service;

import com.hustlebones16.eda.domain.order.event.OrderCreated;
import com.hustlebones16.eda.domain.order.event.OrderResult;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.stereotype.Service;
import org.springframework.util.Assert;

import java.math.BigDecimal;

import static org.springframework.data.mongodb.core.query.Criteria.where;
import static org.springframework.data.mongodb.core.query.Query.query;

@Service
public class OrderService {
    // Regla de ejemplo para que la saga pueda fallar
    private static final BigDecimal MAX_AMOUNT = new BigDecimal("1000");

    private final MongoTemplate mongoTemplate;

    public OrderService(MongoTemplate mongoTemplate){
        this.mongoTemplate = mongoTemplate;
    }

    /** Acepta o rechaza la orden y guarda la decisión. Upsert porque Kafka puede entregar el mismo mensaje más de una vez. */
    public OrderResult processOrder(OrderCreated event){
        Assert.hasText(event.orderId(), "El evento no trae orderId");
        Assert.notNull(event.amount(), "El evento no trae amount");
        String status = event.amount().compareTo(MAX_AMOUNT) <= 0 ? "CONFIRMED" : "REJECTED";
        mongoTemplate.upsert(query(where("orderId").is(event.orderId())),
                Update.update("status", status), "orders");
        return new OrderResult(event.orderId(), status);
    }
}
