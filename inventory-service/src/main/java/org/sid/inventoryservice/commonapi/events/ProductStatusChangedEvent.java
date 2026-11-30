package org.sid.inventoryservice.commonapi.events;

import org.sid.inventoryservice.commonapi.enums.ProductStatus;

public class ProductStatusChangedEvent extends BaseEvent<String> {
    private final ProductStatus status;

    public ProductStatusChangedEvent(String id, ProductStatus status) {
        super(id);
        this.status = status;
    }

    public ProductStatus getStatus() {
        return status;
    }
}
