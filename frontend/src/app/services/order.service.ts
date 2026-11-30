import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { Order, OrderStatus } from '../models/models';

@Injectable({
  providedIn: 'root'
})
export class OrderService {
  private gatewayUrl = 'http://localhost:8888/orders';

  constructor(private http: HttpClient) {}

  getAllOrders(): Observable<Order[]> {
    return this.http.get<Order[]>(`${this.gatewayUrl}/queries/all`);
  }

  getOrderById(id: string): Observable<Order> {
    return this.http.get<Order>(`${this.gatewayUrl}/queries/byId/${id}`);
  }

  createOrder(order: any): Observable<string> {
    return this.http.post(`${this.gatewayUrl}/commands/create`, order, { responseType: 'text' });
  }

  changeOrderStatus(orderId: string, status: OrderStatus): Observable<string> {
    return this.http.put(`${this.gatewayUrl}/commands/changeStatus`, {
      orderId,
      status
    }, { responseType: 'text' });
  }
}
