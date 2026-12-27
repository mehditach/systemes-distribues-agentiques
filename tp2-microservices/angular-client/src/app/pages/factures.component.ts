import { DecimalPipe } from '@angular/common';
import { Component, inject } from '@angular/core';
import { toSignal } from '@angular/core/rxjs-interop';
import { ApiService, Facture } from '../api.service';

@Component({
  selector: 'app-factures',
  imports: [DecimalPipe],
  template: `
    <h1>Factures</h1>
    @for (f of factures(); track f.id) {
      <section>
        <h2>Facture n°{{ f.id }} : {{ f.customer.name }} <small>{{ f.billingDate }}</small></h2>
        <table>
          <tr><th>Produit</th><th>Quantité</th><th>Prix unitaire (MAD)</th></tr>
          @for (l of f.productItems; track $index) {
            <tr><td>{{ l.product.name }}</td><td>{{ l.quantity }}</td><td>{{ l.unitPrice | number: '1.2-2' }}</td></tr>
          }
          <tr><th colspan="2">Total</th><th>{{ total(f) | number: '1.2-2' }} MAD</th></tr>
        </table>
      </section>
    }
  `,
})
export class FacturesComponent {
  factures = toSignal(inject(ApiService).factures(), { initialValue: [] });

  total(f: Facture) {
    return f.productItems.reduce((somme, l) => somme + l.quantity * l.unitPrice, 0);
  }
}
