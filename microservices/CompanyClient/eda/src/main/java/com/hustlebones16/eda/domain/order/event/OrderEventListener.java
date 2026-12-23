package com.hustlebones16.eda.domain.order.event;

import com.hustlebones16.eda.domain.order.service.OrderService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.function.Function;

/** CONSUMER + PRODUCER: recibe de orders-topic y lo que devuelve se envía a orders-result-topic. */
@Configuration
public class OrderEventListener {

    // El nombre del bean define los bindings "orderCreated-in-0" y "orderCreated-out-0" de application.yml
    @Bean
    public Function<OrderCreated, OrderResult> orderCreated(OrderService orderService){
        return orderService::processOrder;
    }
}
