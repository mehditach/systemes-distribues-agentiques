import { Routes } from '@angular/router';
import { Accounts } from './pages/accounts';
import { Bot } from './pages/bot';
import { Customers } from './pages/customers';

export const routes: Routes = [
  { path: 'accounts', component: Accounts },
  { path: 'customers', component: Customers },
  { path: 'bot', component: Bot },
  { path: '', pathMatch: 'full', redirectTo: 'accounts' },
];
