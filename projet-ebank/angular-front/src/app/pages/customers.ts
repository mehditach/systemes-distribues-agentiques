import { Component, inject } from '@angular/core';
import { rxResource } from '@angular/core/rxjs-interop';
import { BankService } from '../services/bank.service';

@Component({
  selector: 'app-customers',
  template: `
    <h4>Clients</h4>
    @if (customers.error()) {
      <div class="alert alert-danger">Impossible de charger les clients.</div>
    } @else if (customers.hasValue()) {
      <table class="table table-bordered table-sm">
        <thead><tr><th>N°</th><th>Nom</th><th>E-mail</th></tr></thead>
        <tbody>
          @for (c of customers.value(); track c.id) {
            <tr><td>{{ c.id }}</td><td>{{ c.name }}</td><td>{{ c.email }}</td></tr>
          }
        </tbody>
      </table>
    }
  `,
})
export class Customers {
  private readonly bank = inject(BankService);
  protected readonly customers = rxResource({ stream: () => this.bank.customers() });
}
