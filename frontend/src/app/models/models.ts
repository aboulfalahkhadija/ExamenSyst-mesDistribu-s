export interface Customer {
  id: string;
  name: string;
  address: string;
  email: string;
  phone: string;
}

export interface Category {
  id: string;
  name: string;
  description: string;
}

export type ProductStatus = 'DISPONIBLE' | 'RUPTURE' | 'PRODUCTION' | 'ABANDON';

export interface Product {
  id: string;
  name: string;
  price: number;
  stockQuantity: number;
  status: ProductStatus;
  category?: Category;
}

export type OrderStatus = 'CREE' | 'ACTIVEE' | 'ABANDONNEE' | 'EN_PREPARATION' | 'EXPEDIEE' | 'LIVREE';

export interface OrderLineItem {
  id?: string;
  productId: string;
  quantity: number;
  unitPrice: number;
  discount: number;
}

export interface Order {
  id: string;
  customerId: string;
  orderDate: string;
  deliveryDate: string;
  deliveryAddress: string;
  status: OrderStatus;
  totalAmount: number;
  lineItems: OrderLineItem[];
}

export interface OrderAnalyticsResult {
  orderCount: number;
  totalAmount: number;
  windowStart: number;
  windowEnd: number;
}
