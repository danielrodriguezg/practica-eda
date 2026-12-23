package com.hustlebones16.eda.domain.order.saga;

import com.hustlebones16.eda.domain.order.event.OrderResult;
import com.hustlebones16.eda.domain.order.service.OrderService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.function.Consumer;

/** Último paso de la saga: confirma la orden o la compensa según lo que respondió CompanyClient. */
@Configuration
public class OrderSaga {

    @Bean
    public Consumer<OrderResult> orderResult(OrderService orderService){
        return result -> {
            switch (result.status()) {
                case "CONFIRMED" -> orderService.closeOrder(result.orderId(), "CONFIRMED");
                case "REJECTED" -> orderService.closeOrder(result.orderId(), "CANCELLED"); // compensación
                default -> throw new IllegalArgumentException("Resultado desconocido: " + result.status());
            }
        };
    }
}
