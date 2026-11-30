import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { Category, Product, ProductStatus } from '../models/models';

@Injectable({
  providedIn: 'root'
})
export class InventoryService {
  private gatewayUrl = 'http://localhost:8888';

  constructor(private http: HttpClient) {}

  getCategories(): Observable<Category[]> {
    return this.http.get<Category[]>(`${this.gatewayUrl}/inventory/queries/categories`);
  }

  createCategory(category: { name: string; description: string }): Observable<string> {
    return this.http.post(`${this.gatewayUrl}/categories/commands/create`, category, { responseType: 'text' });
  }

  getProducts(): Observable<Product[]> {
    return this.http.get<Product[]>(`${this.gatewayUrl}/inventory/queries/products`);
  }

  getProductsByCategory(categoryId: string): Observable<Product[]> {
    return this.http.get<Product[]>(`${this.gatewayUrl}/inventory/queries/byCategory/${categoryId}`);
  }

  createProduct(product: {
    name: string;
    price: number;
    stockQuantity: number;
    status: ProductStatus;
    categoryId: string;
  }): Observable<string> {
    return this.http.post(`${this.gatewayUrl}/products/commands/create`, product, { responseType: 'text' });
  }

  updateStock(productId: string, quantity: number): Observable<string> {
    return this.http.put(`${this.gatewayUrl}/products/commands/updateStock`, {
      productId,
      quantity
    }, { responseType: 'text' });
  }
}
