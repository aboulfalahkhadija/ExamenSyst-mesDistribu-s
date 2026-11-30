import { Component, OnInit } from '@angular/core';
import { CustomerService } from '../../services/customer.service';
import { Customer } from '../../models/models';

@Component({
  selector: 'app-customers',
  templateUrl: './customers.component.html'
})
export class CustomersComponent implements OnInit {
  customers: Customer[] = [];
  loading = false;
  newCustomer = {
    name: '',
    address: '',
    email: '',
    phone: ''
  };

  constructor(private customerService: CustomerService) {}

  ngOnInit(): void {
    this.loadCustomers();
  }

  loadCustomers(): void {
    this.loading = true;
    this.customerService.getAllCustomers().subscribe({
      next: data => {
        this.customers = data;
        this.loading = false;
      },
      error: err => {
        console.error('Erreur chargement clients', err);
        this.loading = false;
      }
    });
  }

  onSubmit(): void {
    if (!this.newCustomer.name || !this.newCustomer.email) return;

    this.customerService.createCustomer(this.newCustomer).subscribe({
      next: () => {
        this.newCustomer = { name: '', address: '', email: '', phone: '' };
        setTimeout(() => this.loadCustomers(), 1000);
      },
      error: err => console.error('Erreur création client', err)
    });
  }
}
