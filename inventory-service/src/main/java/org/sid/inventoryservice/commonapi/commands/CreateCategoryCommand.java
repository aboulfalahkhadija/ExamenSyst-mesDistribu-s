package org.sid.inventoryservice.commonapi.commands;

public class CreateCategoryCommand extends BaseCommand<String> {
    private final String name;
    private final String description;

    public CreateCategoryCommand(String id, String name, String description) {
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
