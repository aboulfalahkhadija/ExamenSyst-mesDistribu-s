package org.sid.orderservice.query.services;

import lombok.extern.slf4j.Slf4j;
import org.axonframework.eventhandling.EventHandler;
import org.sid.orderservice.commonapi.dtos.OrderLineItemDTO;
import org.sid.orderservice.commonapi.events.OrderCreatedEvent;
import org.sid.orderservice.commonapi.events.OrderStatusChangedEvent;
import org.sid.orderservice.query.entities.Order;
import org.sid.orderservice.query.entities.OrderLineItem;
import org.sid.orderservice.query.repositories.OrderRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
@Transactional
@Slf4j
public class OrderEventHandler {

    private final OrderRepository orderRepository;

    public OrderEventHandler(OrderRepository orderRepository) {
        this.orderRepository = orderRepository;
    }

    @EventHandler
    public void on(OrderCreatedEvent event) {
        log.info("Handling OrderCreatedEvent for Order ID: {}", event.getId());

        Order order = Order.builder()
                .id(event.getId())
                .customerId(event.getCustomerId())
                .orderDate(event.getOrderDate())
                .deliveryDate(event.getDeliveryDate())
                .deliveryAddress(event.getDeliveryAddress())
                .status(event.getStatus())
                .totalAmount(event.getTotalAmount())
                .lineItems(new ArrayList<>())
                .build();

        if (event.getLineItems() != null) {
            for (OrderLineItemDTO itemDTO : event.getLineItems()) {
                OrderLineItem lineItem = OrderLineItem.builder()
                        .id(itemDTO.getId())
                        .productId(itemDTO.getProductId())
                        .quantity(itemDTO.getQuantity())
                        .unitPrice(itemDTO.getUnitPrice())
                        .discount(itemDTO.getDiscount())
                        .order(order)
                        .build();
                order.getLineItems().add(lineItem);
            }
        }

        orderRepository.save(order);
    }

    @EventHandler
    public void on(OrderStatusChangedEvent event) {
        log.info("Handling OrderStatusChangedEvent for Order ID: {} -> {}", event.getId(), event.getStatus());
        orderRepository.findById(event.getId()).ifPresent(order -> {
            order.setStatus(event.getStatus());
            orderRepository.save(order);
        });
    }
}
