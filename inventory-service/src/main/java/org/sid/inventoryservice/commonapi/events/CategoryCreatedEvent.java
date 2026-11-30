package org.sid.inventoryservice.commonapi.events;

public class CategoryCreatedEvent extends BaseEvent<String> {
    private final String name;
    private final String description;

    public CategoryCreatedEvent(String id, String name, String description) {
        super(id);
        this.name = name;
        this.description = description;
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }
}
