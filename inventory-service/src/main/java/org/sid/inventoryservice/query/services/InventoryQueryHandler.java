package org.sid.inventoryservice.query.services;

import org.axonframework.queryhandling.QueryHandler;
import org.sid.inventoryservice.commonapi.queries.GetAllCategoriesQuery;
import org.sid.inventoryservice.commonapi.queries.GetAllProductsQuery;
import org.sid.inventoryservice.commonapi.queries.GetProductByIdQuery;
import org.sid.inventoryservice.commonapi.queries.GetProductsByCategoryQuery;
import org.sid.inventoryservice.query.entities.Category;
import org.sid.inventoryservice.query.entities.Product;
import org.sid.inventoryservice.query.repositories.CategoryRepository;
import org.sid.inventoryservice.query.repositories.ProductRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class InventoryQueryHandler {

    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;

    public InventoryQueryHandler(ProductRepository productRepository, CategoryRepository categoryRepository) {
        this.productRepository = productRepository;
        this.categoryRepository = categoryRepository;
    }

    @QueryHandler
    public List<Category> handle(GetAllCategoriesQuery query) {
        return categoryRepository.findAll();
    }

    @QueryHandler
    public List<Product> handle(GetAllProductsQuery query) {
        return productRepository.findAll();
    }

    @QueryHandler
    public Product handle(GetProductByIdQuery query) {
        return productRepository.findById(query.getId())
                .orElseThrow(() -> new RuntimeException("Produit introuvable avec l'ID : " + query.getId()));
    }

    @QueryHandler
    public List<Product> handle(GetProductsByCategoryQuery query) {
        return productRepository.findByCategoryId(query.getCategoryId());
    }
}
