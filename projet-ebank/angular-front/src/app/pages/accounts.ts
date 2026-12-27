import { DatePipe, DecimalPipe } from '@angular/common';
import { Component, inject, signal } from '@angular/core';
import { rxResource } from '@angular/core/rxjs-interop';
import { FormField, form, min, required, submit } from '@angular/forms/signals';
import { firstValueFrom } from 'rxjs';
import { AccountOperation } from '../models/bank.model';
import { BankService } from '../services/bank.service';

@Component({
  selector: 'app-accounts',
  imports: [DatePipe, DecimalPipe, FormField],
  template: `
    <h4>Comptes bancaires</h4>
    @if (accounts.error()) {
      <div class="alert alert-danger">Impossible de charger les comptes.</div>
    } @else if (accounts.hasValue()) {
      <table class="table table-bordered table-hover table-sm">
        <thead><tr><th>Compte</th><th>Client</th><th>Type</th><th>Solde (MAD)</th><th>Création</th><th></th></tr></thead>
        <tbody>
          @for (a of accounts.value(); track a.id) {
            <tr>
              <td>{{ a.id }}</td>
              <td>{{ a.customerId }}</td>
              <td>{{ a.type === 'CURRENT_ACCOUNT' ? 'Courant' : 'Épargne' }}</td>
              <td class="text-end">{{ a.balance | number: '1.2-2' }}</td>
              <td>{{ a.createdAt | date: 'dd/MM/yyyy HH:mm' }}</td>
              <td><button class="btn btn-sm btn-outline-primary" (click)="statement(a.id)">Relevé</button></td>
            </tr>
          }
        </tbody>
      </table>
    }

    @if (selected(); as id) {
      <h5>Relevé du compte {{ id }}</h5>
      <table class="table table-sm">
        <tbody>
          @for (o of operations(); track o.id) {
            <tr>
              <td>{{ o.date | date: 'dd/MM/yyyy HH:mm' }}</td>
              <td>{{ o.label }}</td>
              <td class="text-end" [class.text-success]="o.type === 'CREDIT'" [class.text-danger]="o.type === 'DEBIT'">
                {{ o.type === 'CREDIT' ? '+' : '-' }}{{ o.amount | number: '1.2-2' }}
              </td>
            </tr>
          } @empty {
            <tr><td class="text-muted">Aucune opération.</td></tr>
          }
        </tbody>
      </table>
    }

    <h5 class="mt-4">Nouveau compte</h5>
    <form class="row g-2" (submit)="create($event)">
      <div class="col-auto"><label class="form-label">Client</label>
        <input class="form-control" type="number" [formField]="accountForm.customerId" /></div>
      <div class="col-auto"><label class="form-label">Solde initial</label>
        <input class="form-control" type="number" [formField]="accountForm.balance" /></div>
      <div class="col-auto"><label class="form-label">Type</label>
        <select class="form-select" [formField]="accountForm.type">
          <option value="CURRENT_ACCOUNT">Courant</option>
          <option value="SAVING_ACCOUNT">Épargne</option>
        </select></div>
      <div class="col-auto align-self-end"><button class="btn btn-primary">Ajouter</button></div>
    </form>
    @for (e of accountForm.balance().errors(); track e.kind) { <div class="text-danger">{{ e.message }}</div> }
    @for (e of accountForm.customerId().errors(); track e.kind) { <div class="text-danger">{{ e.message }}</div> }
    @if (message()) { <div class="mt-2 alert alert-info">{{ message() }}</div> }
  `,
})
export class Accounts {
  private readonly bank = inject(BankService);

  protected readonly accounts = rxResource({ stream: () => this.bank.accounts() });
  protected readonly selected = signal('');
  protected readonly operations = signal<AccountOperation[]>([]);
  protected readonly message = signal('');

  // Formulaire basé sur les signaux (nouveauté d'Angular 21)
  private readonly model = signal({ customerId: 1, balance: 1000, type: 'CURRENT_ACCOUNT' });
  protected readonly accountForm = form(this.model, (path) => {
    required(path.customerId, { message: 'Le client est obligatoire' });
    min(path.customerId, 1, { message: 'Identifiant de client invalide' });
    min(path.balance, 0, { message: 'Le solde doit être positif' });
  });

  statement(id: string) {
    this.selected.set(id);
    this.bank.operations(id).subscribe((list) => this.operations.set(list));
  }

  create(event: Event) {
    event.preventDefault();
    submit(this.accountForm, async () => {
      try {
        await firstValueFrom(this.bank.createAccount(this.model()));
        this.message.set('Compte créé.');
        this.accounts.reload();
      } catch {
        this.message.set('Création refusée : vérifiez que le client existe.');
      }
    });
  }
}
