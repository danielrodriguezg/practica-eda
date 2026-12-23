package com.hustlebones16.eda.domain.order.event;

/** Respuesta de CompanyClient: status es CONFIRMED o REJECTED. */
public record OrderResult(String orderId, String status) {
}
