package org.sid.inventoryservice.commonapi.commands;

import org.sid.inventoryservice.commonapi.enums.ProductStatus;

public class CreateProductCommand extends BaseCommand<String> {
    private final String name;
    private final double price;
    private final int stockQuantity;
    private final ProductStatus status;
    private final String categoryId;

    public CreateProductCommand(String id, String name, double price, int stockQuantity, ProductStatus status, String categoryId) {
        super(id);
        this.name = name;
        this.price = price;
        this.stockQuantity = stockQuantity;
        this.status = status;
        this.categoryId = categoryId;
    }

    public String getName() {
        return name;
    }

    public double getPrice() {
        return price;
    }

    public int getStockQuantity() {
        return stockQuantity;
    }

    public ProductStatus getStatus() {
        return status;
    }

    public String getCategoryId() {
        return categoryId;
    }
}
