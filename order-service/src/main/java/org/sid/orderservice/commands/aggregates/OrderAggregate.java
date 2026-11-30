package org.sid.orderservice.commands.aggregates;

import org.axonframework.commandhandling.CommandHandler;
import org.axonframework.eventsourcing.EventSourcingHandler;
import org.axonframework.modelling.command.AggregateIdentifier;
import org.axonframework.modelling.command.AggregateLifecycle;
import org.axonframework.spring.stereotype.Aggregate;
import org.sid.orderservice.commonapi.commands.ChangeOrderStatusCommand;
import org.sid.orderservice.commonapi.commands.CreateOrderCommand;
import org.sid.orderservice.commonapi.dtos.OrderLineItemDTO;
import org.sid.orderservice.commonapi.enums.OrderStatus;
import org.sid.orderservice.commonapi.events.OrderCreatedEvent;
import org.sid.orderservice.commonapi.events.OrderStatusChangedEvent;

import java.util.Date;
import java.util.List;

@Aggregate
public class OrderAggregate {

    @AggregateIdentifier
    private String orderId;
    private String customerId;
    private Date orderDate;
    private Date deliveryDate;
    private String deliveryAddress;
    private OrderStatus status;
    private List<OrderLineItemDTO> lineItems;
    private double totalAmount;

    public OrderAggregate() {
    }

    @CommandHandler
    public OrderAggregate(CreateOrderCommand command) {
        if (command.getLineItems() == null || command.getLineItems().isEmpty()) {
            throw new IllegalArgumentException("Une commande doit contenir au moins une ligne de commande");
        }
        if (command.getCustomerId() == null || command.getCustomerId().isBlank()) {
            throw new IllegalArgumentException("L'identifiant du client est obligatoire");
        }

        double total = 0.0;
        for (OrderLineItemDTO item : command.getLineItems()) {
            double lineTotal = item.getQuantity() * (item.getUnitPrice() - item.getDiscount());
            total += Math.max(0, lineTotal);
        }

        AggregateLifecycle.apply(new OrderCreatedEvent(
                command.getId(),
                command.getCustomerId(),
                command.getOrderDate() != null ? command.getOrderDate() : new Date(),
                command.getDeliveryDate(),
                command.getDeliveryAddress(),
                OrderStatus.CREE,
                command.getLineItems(),
                total
        ));
    }

    @EventSourcingHandler
    public void on(OrderCreatedEvent event) {
        this.orderId = event.getId();
        this.customerId = event.getCustomerId();
        this.orderDate = event.getOrderDate();
        this.deliveryDate = event.getDeliveryDate();
        this.deliveryAddress = event.getDeliveryAddress();
        this.status = event.getStatus();
        this.lineItems = event.getLineItems();
        this.totalAmount = event.getTotalAmount();
    }

    @CommandHandler
    public void handle(ChangeOrderStatusCommand command) {
        if (this.status == OrderStatus.ABANDONNEE || this.status == OrderStatus.LIVREE) {
            throw new IllegalStateException("Impossible de modifier le statut d'une commande déjà terminée ou abandonnée");
        }
        AggregateLifecycle.apply(new OrderStatusChangedEvent(
                command.getId(),
                command.getStatus()
        ));
    }

    @EventSourcingHandler
    public void on(OrderStatusChangedEvent event) {
        this.status = event.getStatus();
    }
}
