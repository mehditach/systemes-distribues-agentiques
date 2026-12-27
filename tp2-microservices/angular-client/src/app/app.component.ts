import { Component } from '@angular/core';
import { RouterLink, RouterLinkActive, RouterOutlet } from '@angular/router';

@Component({
  selector: 'app-root',
  imports: [RouterOutlet, RouterLink, RouterLinkActive],
  template: `
    <header>
      <strong>ENSET Factures</strong>
      <nav>
        <a routerLink="/clients" routerLinkActive="actif">Clients</a>
        <a routerLink="/produits" routerLinkActive="actif">Produits</a>
        <a routerLink="/factures" routerLinkActive="actif">Factures</a>
        <a routerLink="/chat" routerLinkActive="actif">Assistant IA</a>
      </nav>
      <span class="etudiant">Elmehdi TACHTOUKT</span>
    </header>
    <main><router-outlet /></main>
  `,
})
export class AppComponent {}
