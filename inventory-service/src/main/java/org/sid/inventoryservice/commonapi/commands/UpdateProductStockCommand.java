package org.sid.inventoryservice.commonapi.commands;

public class UpdateProductStockCommand extends BaseCommand<String> {
    private final int quantity;

    public UpdateProductStockCommand(String id, int quantity) {
        super(id);
        this.quantity = quantity;
    }

    public int getQuantity() {
        return quantity;
    }
}
