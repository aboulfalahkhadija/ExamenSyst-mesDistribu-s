package org.sid.orderservice.commonapi.events;

import org.sid.orderservice.commonapi.enums.OrderStatus;

public class OrderStatusChangedEvent extends BaseEvent<String> {
    private final OrderStatus status;

    public OrderStatusChangedEvent(String id, OrderStatus status) {
        super(id);
        this.status = status;
    }

    public OrderStatus getStatus() {
        return status;
    }
}
