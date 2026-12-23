package com.hustlebones16.eda.domain.order.controller;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.hustlebones16.eda.domain.order.entity.Order;
import com.hustlebones16.eda.domain.order.service.OrderService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;

@RestController
public class OrderController {
    public record CreateOrderRequest(BigDecimal amount) {
    }

    private final OrderService orderService;

    public OrderController(OrderService orderService){
        this.orderService = orderService;
    }

    @PostMapping("/orders")
    @ResponseStatus(HttpStatus.CREATED)
    public Order createOrder(@RequestBody CreateOrderRequest request) throws JsonProcessingException {
        if (request.amount() == null || request.amount().signum() <= 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "amount debe ser mayor que 0");
        }
        return orderService.createOrder(request.amount());
    }
}
