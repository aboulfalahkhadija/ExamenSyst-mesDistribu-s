package org.sid.orderservice.kafka;

import lombok.extern.slf4j.Slf4j;
import org.axonframework.eventhandling.EventHandler;
import org.sid.orderservice.commonapi.events.OrderCreatedEvent;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class OrderKafkaProducer {

    private final KafkaTemplate<String, OrderKafkaDTO> kafkaTemplate;
    public static final String ORDERS_TOPIC = "orders-topic";

    public OrderKafkaProducer(KafkaTemplate<String, OrderKafkaDTO> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    @EventHandler
    public void on(OrderCreatedEvent event) {
        OrderKafkaDTO kafkaMessage = OrderKafkaDTO.builder()
                .orderId(event.getId())
                .customerId(event.getCustomerId())
                .totalAmount(event.getTotalAmount())
                .orderDate(event.getOrderDate())
                .status(event.getStatus().name())
                .build();

        log.info("Publishing order to Kafka topic '{}': {}", ORDERS_TOPIC, kafkaMessage);
        kafkaTemplate.send(ORDERS_TOPIC, kafkaMessage.getOrderId(), kafkaMessage);
    }
}
