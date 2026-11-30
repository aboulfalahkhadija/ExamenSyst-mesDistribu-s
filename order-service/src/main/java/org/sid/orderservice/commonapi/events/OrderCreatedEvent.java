package org.sid.orderservice.commonapi.events;

import org.sid.orderservice.commonapi.dtos.OrderLineItemDTO;
import org.sid.orderservice.commonapi.enums.OrderStatus;

import java.util.Date;
import java.util.List;

public class OrderCreatedEvent extends BaseEvent<String> {
    private final String customerId;
    private final Date orderDate;
    private final Date deliveryDate;
    private final String deliveryAddress;
    private final OrderStatus status;
    private final List<OrderLineItemDTO> lineItems;
    private final double totalAmount;

    public OrderCreatedEvent(String id, String customerId, Date orderDate, Date deliveryDate, String deliveryAddress, OrderStatus status, List<OrderLineItemDTO> lineItems, double totalAmount) {
        super(id);
        this.customerId = customerId;
        this.orderDate = orderDate;
        this.deliveryDate = deliveryDate;
        this.deliveryAddress = deliveryAddress;
        this.status = status;
        this.lineItems = lineItems;
        this.totalAmount = totalAmount;
    }

    public String getCustomerId() {
        return customerId;
    }

    public Date getOrderDate() {
        return orderDate;
    }

    public Date getDeliveryDate() {
        return deliveryDate;
    }

    public String getDeliveryAddress() {
        return deliveryAddress;
    }

    public OrderStatus getStatus() {
        return status;
    }

    public List<OrderLineItemDTO> getLineItems() {
        return lineItems;
    }

    public double getTotalAmount() {
        return totalAmount;
    }
}
