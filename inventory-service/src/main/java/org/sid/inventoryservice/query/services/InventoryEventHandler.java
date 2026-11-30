package org.sid.inventoryservice.query.services;

import lombok.extern.slf4j.Slf4j;
import org.axonframework.eventhandling.EventHandler;
import org.sid.inventoryservice.commonapi.enums.ProductStatus;
import org.sid.inventoryservice.commonapi.events.CategoryCreatedEvent;
import org.sid.inventoryservice.commonapi.events.ProductCreatedEvent;
import org.sid.inventoryservice.commonapi.events.ProductStatusChangedEvent;
import org.sid.inventoryservice.commonapi.events.ProductStockUpdatedEvent;
import org.sid.inventoryservice.query.entities.Category;
import org.sid.inventoryservice.query.entities.Product;
import org.sid.inventoryservice.query.repositories.CategoryRepository;
import org.sid.inventoryservice.query.repositories.ProductRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
@Slf4j
public class InventoryEventHandler {

    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;

    public InventoryEventHandler(ProductRepository productRepository, CategoryRepository categoryRepository) {
        this.productRepository = productRepository;
        this.categoryRepository = categoryRepository;
    }

    @EventHandler
    public void on(CategoryCreatedEvent event) {
        log.info("Handling CategoryCreatedEvent: {}", event.getId());
        Category category = Category.builder()
                .id(event.getId())
                .name(event.getName())
                .description(event.getDescription())
                .build();
        categoryRepository.save(category);
    }

    @EventHandler
    public void on(ProductCreatedEvent event) {
        log.info("Handling ProductCreatedEvent: {}", event.getId());
        Category category = null;
        if (event.getCategoryId() != null) {
            category = categoryRepository.findById(event.getCategoryId()).orElse(null);
        }

        Product product = Product.builder()
                .id(event.getId())
                .name(event.getName())
                .price(event.getPrice())
                .stockQuantity(event.getStockQuantity())
                .status(event.getStatus())
                .category(category)
                .build();
        productRepository.save(product);
    }

    @EventHandler
    public void on(ProductStockUpdatedEvent event) {
        log.info("Handling ProductStockUpdatedEvent: {} (delta: {})", event.getId(), event.getQuantity());
        productRepository.findById(event.getId()).ifPresent(product -> {
            int newStock = product.getStockQuantity() + event.getQuantity();
            product.setStockQuantity(newStock);
            if (newStock <= 0 && product.getStatus() == ProductStatus.DISPONIBLE) {
                product.setStatus(ProductStatus.RUPTURE);
            }
            productRepository.save(product);
        });
    }

    @EventHandler
    public void on(ProductStatusChangedEvent event) {
        log.info("Handling ProductStatusChangedEvent: {} -> {}", event.getId(), event.getStatus());
        productRepository.findById(event.getId()).ifPresent(product -> {
            product.setStatus(event.getStatus());
            productRepository.save(product);
        });
    }
}
