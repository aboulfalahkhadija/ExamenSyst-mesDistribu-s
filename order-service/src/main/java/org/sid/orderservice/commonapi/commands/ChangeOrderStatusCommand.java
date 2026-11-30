package org.sid.orderservice.commonapi.commands;

import org.sid.orderservice.commonapi.enums.OrderStatus;

public class ChangeOrderStatusCommand extends BaseCommand<String> {
    private final OrderStatus status;

    public ChangeOrderStatusCommand(String id, OrderStatus status) {
        super(id);
        this.status = status;
    }

    public OrderStatus getStatus() {
        return status;
    }
}
