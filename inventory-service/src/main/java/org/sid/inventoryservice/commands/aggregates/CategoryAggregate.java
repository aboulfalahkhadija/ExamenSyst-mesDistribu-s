package org.sid.inventoryservice.commands.aggregates;

import org.axonframework.commandhandling.CommandHandler;
import org.axonframework.eventsourcing.EventSourcingHandler;
import org.axonframework.modelling.command.AggregateIdentifier;
import org.axonframework.modelling.command.AggregateLifecycle;
import org.axonframework.spring.stereotype.Aggregate;
import org.sid.inventoryservice.commonapi.commands.CreateCategoryCommand;
import org.sid.inventoryservice.commonapi.events.CategoryCreatedEvent;

@Aggregate
public class CategoryAggregate {

    @AggregateIdentifier
    private String categoryId;
    private String name;
    private String description;

    public CategoryAggregate() {
    }

    @CommandHandler
    public CategoryAggregate(CreateCategoryCommand command) {
        if (command.getName() == null || command.getName().isBlank()) {
            throw new IllegalArgumentException("Le nom de la catégorie ne peut pas être vide");
        }
        AggregateLifecycle.apply(new CategoryCreatedEvent(
                command.getId(),
                command.getName(),
                command.getDescription()
        ));
    }

    @EventSourcingHandler
    public void on(CategoryCreatedEvent event) {
        this.categoryId = event.getId();
        this.name = event.getName();
        this.description = event.getDescription();
    }
}
