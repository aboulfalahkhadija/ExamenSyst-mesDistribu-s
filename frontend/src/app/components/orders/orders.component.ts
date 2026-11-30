import { Component, OnInit } from '@angular/core';
import { OrderService } from '../../services/order.service';
import { CustomerService } from '../../services/customer.service';
import { InventoryService } from '../../services/inventory.service';
import { Customer, Order, OrderStatus, Product } from '../../models/models';

@Component({
  selector: 'app-orders',
  templateUrl: './orders.component.html'
})
export class OrdersComponent implements OnInit {
  orders: Order[] = [];
  customers: Customer[] = [];
  products: Product[] = [];
  loading = false;

  newOrder = {
    customerId: '',
    deliveryDate: new Date(Date.now() + 86400000 * 3).toISOString().substring(0, 10),
    deliveryAddress: '',
    productId: '',
    quantity: 1,
    unitPrice: 0,
    discount: 0
  };

  constructor(
    private orderService: OrderService,
    private customerService: CustomerService,
    private inventoryService: InventoryService
  ) {}

  ngOnInit(): void {
    this.loadOrders();
    this.customerService.getAllCustomers().subscribe(c => (this.customers = c));
    this.inventoryService.getProducts().subscribe(p => (this.products = p));
  }

  loadOrders(): void {
    this.loading = true;
    this.orderService.getAllOrders().subscribe({
      next: data => {
        this.orders = data;
        this.loading = false;
      },
      error: err => {
        console.error('Erreur chargement commandes', err);
        this.loading = false;
      }
    });
  }

  onProductSelect(): void {
    const prod = this.products.find(p => p.id === this.newOrder.productId);
    if (prod) {
      this.newOrder.unitPrice = prod.price;
    }
  }

  onCreateOrder(): void {
    if (!this.newOrder.customerId || !this.newOrder.productId) return;

    const payload = {
      customerId: this.newOrder.customerId,
      deliveryDate: this.newOrder.deliveryDate,
      deliveryAddress: this.newOrder.deliveryAddress,
      lineItems: [
        {
          productId: this.newOrder.productId,
          quantity: this.newOrder.quantity,
          unitPrice: this.newOrder.unitPrice,
          discount: this.newOrder.discount
        }
      ]
    };

    this.orderService.createOrder(payload).subscribe(() => {
      setTimeout(() => this.loadOrders(), 1000);
    });
  }

  updateStatus(orderId: string, status: OrderStatus): void {
    this.orderService.changeOrderStatus(orderId, status).subscribe(() => {
      setTimeout(() => this.loadOrders(), 1000);
    });
  }
}
