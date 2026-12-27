import { Routes } from '@angular/router';
import { ClientsComponent } from './pages/clients.component';
import { ProduitsComponent } from './pages/produits.component';
import { FacturesComponent } from './pages/factures.component';
import { ChatComponent } from './pages/chat.component';

export const routes: Routes = [
  { path: 'clients', component: ClientsComponent },
  { path: 'produits', component: ProduitsComponent },
  { path: 'factures', component: FacturesComponent },
  { path: 'chat', component: ChatComponent },
  { path: '**', redirectTo: 'clients' },
];
