import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { map } from 'rxjs';

export interface Client { id: number; name: string; email: string; }
export interface Produit { id: string; name: string; price: number; quantity: number; }
export interface Ligne { quantity: number; unitPrice: number; product: Produit; }
export interface Facture { id: number; billingDate: string; customer: Client; productItems: Ligne[]; }

/** Tous les appels passent par la gateway (voir proxy.conf.json). */
@Injectable({ providedIn: 'root' })
export class ApiService {
  private http = inject(HttpClient);

  clients() {
    return this.http.get<{ _embedded: { customers: Client[] } }>('/customer-service/api/customers')
      .pipe(map(r => r._embedded.customers));
  }

  produits() {
    return this.http.get<{ _embedded: { products: Produit[] } }>('/inventory-service/api/products')
      .pipe(map(r => r._embedded.products));
  }

  factures() {
    return this.http.get<Facture[]>('/billing-service/api/bills');
  }

  discuter(message: string, conversation: string) {
    return this.http.get('/ai-agent-service/chat', { params: { message, conversation }, responseType: 'text' });
  }
}
