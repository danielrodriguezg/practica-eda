package com.hustlebones16.eda;

import com.hustlebones16.eda.domain.order.entity.Order;
import com.hustlebones16.eda.domain.order.repository.OrderRepository;
import com.hustlebones16.eda.domain.outbox.entity.OutboxEvent;
import com.hustlebones16.eda.domain.outbox.repository.OutboxEventRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.cloud.stream.binder.test.InputDestination;
import org.springframework.cloud.stream.binder.test.OutputDestination;
import org.springframework.cloud.stream.binder.test.TestChannelBinderConfiguration;
import org.springframework.context.annotation.Import;
import org.springframework.messaging.support.GenericMessage;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.*;

// Sin Postgres ni Kafka: repositorios simulados y binder en memoria
@SpringBootTest(properties = "spring.autoconfigure.exclude="
		+ "org.springframework.boot.autoconfigure.jdbc.DataSourceAutoConfiguration,"
		+ "org.springframework.boot.autoconfigure.orm.jpa.HibernateJpaAutoConfiguration,"
		+ "org.springframework.boot.autoconfigure.data.jpa.JpaRepositoriesAutoConfiguration")
@Import(TestChannelBinderConfiguration.class)
class CompanyMessageBrokerApplicationTests {
	@Autowired OutputDestination kafka;
	@Autowired InputDestination results;
	@MockitoBean OrderRepository orders;
	@MockitoBean OutboxEventRepository outbox;

	@Test
	void publicaElOutboxYLoBorra() {
		String json = "{\"orderId\":\"order123\",\"status\":\"CREATED\"}";
		doReturn(List.of(new OutboxEvent(1L, "Order", "order123", "OrderCreated", json)), List.of())
				.when(outbox).findTop100ByOrderById();

		var message = kafka.receive(5000, "orders-topic");

		assertNotNull(message);
		assertEquals(json, new String(message.getPayload()));
		verify(outbox, timeout(1000)).deleteById(1L);
	}

	@Test
	void confirmaLaOrdenAceptada() {
		assertEquals("CONFIRMED", statusTras("CREATED", "CONFIRMED"));
	}

	@Test
	void compensaLaOrdenRechazada() {
		assertEquals("CANCELLED", statusTras("CREATED", "REJECTED"));
	}

	@Test
	void ignoraResultadosDeUnaOrdenCerrada() {
		assertEquals("CANCELLED", statusTras("CANCELLED", "CONFIRMED"));
	}

	private String statusTras(String inicial, String resultado) {
		Order order = new Order(1L, "order123", inicial, BigDecimal.TEN);
		when(orders.findByOrderId("order123")).thenReturn(Optional.of(order));
		String json = "{\"orderId\":\"order123\",\"status\":\"" + resultado + "\"}";
		results.send(new GenericMessage<>(json.getBytes()), "orders-result-topic");
		return order.getStatus();
	}

}
