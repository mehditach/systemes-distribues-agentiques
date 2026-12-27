import { Component, inject } from '@angular/core';
import { toSignal } from '@angular/core/rxjs-interop';
import { ApiService } from '../api.service';

@Component({
  selector: 'app-clients',
  template: `
    <h1>Clients</h1>
    <table>
      <tr><th>N°</th><th>Nom</th><th>Email</th></tr>
      @for (c of clients(); track c.id) {
        <tr><td>{{ c.id }}</td><td>{{ c.name }}</td><td>{{ c.email }}</td></tr>
      }
    </table>
  `,
})
export class ClientsComponent {
  clients = toSignal(inject(ApiService).clients(), { initialValue: [] });
}
