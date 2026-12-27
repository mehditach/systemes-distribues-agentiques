import { DecimalPipe } from '@angular/common';
import { Component, inject } from '@angular/core';
import { toSignal } from '@angular/core/rxjs-interop';
import { ApiService } from '../api.service';

@Component({
  selector: 'app-produits',
  imports: [DecimalPipe],
  template: `
    <h1>Produits</h1>
    <table>
      <tr><th>Code</th><th>Nom</th><th>Prix (MAD)</th><th>Stock</th></tr>
      @for (p of produits(); track p.id) {
        <tr><td>{{ p.id }}</td><td>{{ p.name }}</td><td>{{ p.price | number: '1.2-2' }}</td><td>{{ p.quantity }}</td></tr>
      }
    </table>
  `,
})
export class ProduitsComponent {
  produits = toSignal(inject(ApiService).produits(), { initialValue: [] });
}
