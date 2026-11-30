import { Component, OnInit } from '@angular/core';
import { InventoryService } from '../../services/inventory.service';
import { Category, Product, ProductStatus } from '../../models/models';

@Component({
  selector: 'app-inventory',
  templateUrl: './inventory.component.html'
})
export class InventoryComponent implements OnInit {
  categories: Category[] = [];
  products: Product[] = [];
  selectedCategoryId: string = '';
  loading = false;

  newCategory = { name: '', description: '' };
  newProduct = {
    name: '',
    price: 0,
    stockQuantity: 0,
    status: 'DISPONIBLE' as ProductStatus,
    categoryId: ''
  };

  constructor(private inventoryService: InventoryService) {}

  ngOnInit(): void {
    this.loadData();
  }

  loadData(): void {
    this.loading = true;
    this.inventoryService.getCategories().subscribe(cats => {
      this.categories = cats;
      if (this.categories.length > 0 && !this.newProduct.categoryId) {
        this.newProduct.categoryId = this.categories[0].id;
      }
    });

    this.loadProducts();
  }

  loadProducts(): void {
    this.loading = true;
    if (this.selectedCategoryId) {
      this.inventoryService.getProductsByCategory(this.selectedCategoryId).subscribe(prods => {
        this.products = prods;
        this.loading = false;
      });
    } else {
      this.inventoryService.getProducts().subscribe(prods => {
        this.products = prods;
        this.loading = false;
      });
    }
  }

  onCreateCategory(): void {
    if (!this.newCategory.name) return;
    this.inventoryService.createCategory(this.newCategory).subscribe(() => {
      this.newCategory = { name: '', description: '' };
      setTimeout(() => this.loadData(), 1000);
    });
  }

  onCreateProduct(): void {
    if (!this.newProduct.name || this.newProduct.price <= 0) return;
    this.inventoryService.createProduct(this.newProduct).subscribe(() => {
      this.newProduct.name = '';
      this.newProduct.price = 0;
      this.newProduct.stockQuantity = 0;
      setTimeout(() => this.loadProducts(), 1000);
    });
  }

  addStock(productId: string, qty: number): void {
    this.inventoryService.updateStock(productId, qty).subscribe(() => {
      setTimeout(() => this.loadProducts(), 1000);
    });
  }
}
