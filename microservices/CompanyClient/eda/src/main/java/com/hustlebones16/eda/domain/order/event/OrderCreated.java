package com.hustlebones16.eda.domain.order.event;

import java.math.BigDecimal;

public record OrderCreated(String orderId, String status, BigDecimal amount) {
}
