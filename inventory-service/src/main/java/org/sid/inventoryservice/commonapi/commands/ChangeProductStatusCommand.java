package org.sid.inventoryservice.commonapi.commands;

import org.sid.inventoryservice.commonapi.enums.ProductStatus;

public class ChangeProductStatusCommand extends BaseCommand<String> {
    private final ProductStatus status;

    public ChangeProductStatusCommand(String id, ProductStatus status) {
        super(id);
        this.status = status;
    }

    public ProductStatus getStatus() {
        return status;
    }
}
