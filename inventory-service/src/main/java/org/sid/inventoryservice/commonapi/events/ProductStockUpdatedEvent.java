package org.sid.inventoryservice.commonapi.events;

public class ProductStockUpdatedEvent extends BaseEvent<String> {
    private final int quantity;

    public ProductStockUpdatedEvent(String id, int quantity) {
        super(id);
        this.quantity = quantity;
    }

    public int getQuantity() {
        return quantity;
    }
}
