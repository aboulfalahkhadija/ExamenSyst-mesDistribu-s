package org.sid.orderservice.commonapi.commands;

import org.sid.orderservice.commonapi.dtos.OrderLineItemDTO;

import java.util.Date;
import java.util.List;

public class CreateOrderCommand extends BaseCommand<String> {
    private final String customerId;
    private final Date orderDate;
    private final Date deliveryDate;
    private final String deliveryAddress;
    private final List<OrderLineItemDTO> lineItems;

    public CreateOrderCommand(String id, String customerId, Date orderDate, Date deliveryDate, String deliveryAddress, List<OrderLineItemDTO> lineItems) {
        super(id);
        this.customerId = customerId;
        this.orderDate = orderDate;
        this.deliveryDate = deliveryDate;
        this.deliveryAddress = deliveryAddress;
        this.lineItems = lineItems;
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

    public List<OrderLineItemDTO> getLineItems() {
        return lineItems;
    }
}
