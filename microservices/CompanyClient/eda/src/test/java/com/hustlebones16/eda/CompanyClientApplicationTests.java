package com.hustlebones16.eda;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.cloud.stream.binder.test.InputDestination;
import org.springframework.cloud.stream.binder.test.OutputDestination;
import org.springframework.cloud.stream.binder.test.TestChannelBinderConfiguration;
import org.springframework.context.annotation.Import;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.messaging.support.GenericMessage;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;

// Sin Mongo: MongoTemplate simulado
@SpringBootTest(properties = "spring.autoconfigure.exclude="
		+ "org.springframework.boot.autoconfigure.data.mongo.MongoDataAutoConfiguration")
@Import(TestChannelBinderConfiguration.class) // binder en memoria, no necesita Kafka
class CompanyClientApplicationTests {
	@Autowired InputDestination input;
	@Autowired OutputDestination output;
	@MockitoBean MongoTemplate mongoTemplate;

	@ParameterizedTest
	@CsvSource({"1000, CONFIRMED", "1000.01, REJECTED"})
	void respondeSegunElMonto(String amount, String status) {
		String json = "{\"orderId\":\"order123\",\"status\":\"CREATED\",\"amount\":" + amount + "}";
		input.send(new GenericMessage<>(json.getBytes()), "orders-topic");

		assertEquals("{\"orderId\":\"order123\",\"status\":\"" + status + "\"}",
				new String(output.receive(1000, "orders-result-topic").getPayload()));
		verify(mongoTemplate).upsert(any(), any(), eq("orders"));
	}

}
