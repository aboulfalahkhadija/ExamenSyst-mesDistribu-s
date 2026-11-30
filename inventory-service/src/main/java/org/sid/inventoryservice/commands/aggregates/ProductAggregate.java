package org.sid.inventoryservice.commands.aggregates;

import org.axonframework.commandhandling.CommandHandler;
import org.axonframework.eventsourcing.EventSourcingHandler;
import org.axonframework.modelling.command.AggregateIdentifier;
import org.axonframework.modelling.command.AggregateLifecycle;
import org.axonframework.spring.stereotype.Aggregate;
import org.sid.inventoryservice.commonapi.commands.ChangeProductStatusCommand;
import org.sid.inventoryservice.commonapi.commands.CreateProductCommand;
import org.sid.inventoryservice.commonapi.commands.UpdateProductStockCommand;
import org.sid.inventoryservice.commonapi.enums.ProductStatus;
import org.sid.inventoryservice.commonapi.events.ProductCreatedEvent;
import org.sid.inventoryservice.commonapi.events.ProductStatusChangedEvent;
import org.sid.inventoryservice.commonapi.events.ProductStockUpdatedEvent;

@Aggregate
public class ProductAggregate {

    @AggregateIdentifier
    private String productId;
    private String name;
    private double price;
    private int stockQuantity;
    private ProductStatus status;
    private String categoryId;

    public ProductAggregate() {
    }

    @CommandHandler
    public ProductAggregate(CreateProductCommand command) {
        if (command.getPrice() < 0) {
            throw new IllegalArgumentException("Le prix d'un produit ne peut pas être négatif");
        }
        if (command.getStockQuantity() < 0) {
            throw new IllegalArgumentException("La quantité en stock ne peut pas être négative");
        }
        AggregateLifecycle.apply(new ProductCreatedEvent(
                command.getId(),
                command.getName(),
                command.getPrice(),
                command.getStockQuantity(),
                command.getStatus() != null ? command.getStatus() : ProductStatus.DISPONIBLE,
                command.getCategoryId()
        ));
    }

    @EventSourcingHandler
    public void on(ProductCreatedEvent event) {
        this.productId = event.getId();
        this.name = event.getName();
        this.price = event.getPrice();
        this.stockQuantity = event.getStockQuantity();
        this.status = event.getStatus();
        this.categoryId = event.getCategoryId();
    }

    @CommandHandler
    public void handle(UpdateProductStockCommand command) {
        if (this.stockQuantity + command.getQuantity() < 0) {
            throw new IllegalStateException("Stock insuffisant pour le produit " + this.productId);
        }
        AggregateLifecycle.apply(new ProductStockUpdatedEvent(
                command.getId(),
                command.getQuantity()
        ));
    }

    @EventSourcingHandler
    public void on(ProductStockUpdatedEvent event) {
        this.stockQuantity += event.getQuantity();
        if (this.stockQuantity == 0 && this.status == ProductStatus.DISPONIBLE) {
            this.status = ProductStatus.RUPTURE;
        }
    }

    @CommandHandler
    public void handle(ChangeProductStatusCommand command) {
        AggregateLifecycle.apply(new ProductStatusChangedEvent(
                command.getId(),
                command.getStatus()
        ));
    }

    @EventSourcingHandler
    public void on(ProductStatusChangedEvent event) {
        this.status = event.getStatus();
    }
}
