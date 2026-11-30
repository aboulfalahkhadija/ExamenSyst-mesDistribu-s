import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { Customer } from '../models/models';

@Injectable({
  providedIn: 'root'
})
export class CustomerService {
  private gatewayUrl = 'http://localhost:8888/customers';

  constructor(private http: HttpClient) {}

  getAllCustomers(): Observable<Customer[]> {
    return this.http.get<Customer[]>(`${this.gatewayUrl}/queries/all`);
  }

  getCustomerById(id: string): Observable<Customer> {
    return this.http.get<Customer>(`${this.gatewayUrl}/queries/byId/${id}`);
  }

  createCustomer(customer: { name: string; address: string; email: string; phone: string }): Observable<string> {
    return this.http.post(`${this.gatewayUrl}/commands/create`, customer, { responseType: 'text' });
  }
}
