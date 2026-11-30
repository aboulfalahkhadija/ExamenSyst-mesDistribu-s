package org.sid.inventoryservice.commonapi.dtos;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.sid.inventoryservice.commonapi.enums.ProductStatus;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CreateProductRequestDTO {
    private String name;
    private double price;
    private int stockQuantity;
    private ProductStatus status;
    private String categoryId;
}
