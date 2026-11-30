package org.sid.inventoryservice.query.controllers;

import org.axonframework.messaging.responsetypes.ResponseTypes;
import org.axonframework.queryhandling.QueryGateway;
import org.sid.inventoryservice.commonapi.queries.GetAllCategoriesQuery;
import org.sid.inventoryservice.commonapi.queries.GetAllProductsQuery;
import org.sid.inventoryservice.commonapi.queries.GetProductByIdQuery;
import org.sid.inventoryservice.commonapi.queries.GetProductsByCategoryQuery;
import org.sid.inventoryservice.query.entities.Category;
import org.sid.inventoryservice.query.entities.Product;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.concurrent.CompletableFuture;

@RestController
@RequestMapping("/inventory/queries")
public class InventoryQueryController {

    private final QueryGateway queryGateway;

    public InventoryQueryController(QueryGateway queryGateway) {
        this.queryGateway = queryGateway;
    }

    @GetMapping("/categories")
    public CompletableFuture<List<Category>> getAllCategories() {
        return queryGateway.query(
                new GetAllCategoriesQuery(),
                ResponseTypes.multipleInstancesOf(Category.class)
        );
    }

    @GetMapping("/products")
    public CompletableFuture<List<Product>> getAllProducts() {
        return queryGateway.query(
                new GetAllProductsQuery(),
                ResponseTypes.multipleInstancesOf(Product.class)
        );
    }

    @GetMapping("/products/{id}")
    public CompletableFuture<Product> getProductById(@PathVariable String id) {
        return queryGateway.query(
                new GetProductByIdQuery(id),
                ResponseTypes.instanceOf(Product.class)
        );
    }

    @GetMapping("/products/byCategory/{categoryId}")
    public CompletableFuture<List<Product>> getProductsByCategory(@PathVariable String categoryId) {
        return queryGateway.query(
                new GetProductsByCategoryQuery(categoryId),
                ResponseTypes.multipleInstancesOf(Product.class)
        );
    }
}
