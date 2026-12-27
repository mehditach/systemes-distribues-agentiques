import { Component, inject } from '@angular/core';
import { RouterLink, RouterLinkActive, RouterOutlet } from '@angular/router';
import { LoadingService } from './services/loading.service';

@Component({
  selector: 'app-root',
  imports: [RouterOutlet, RouterLink, RouterLinkActive],
  template: `
    <nav class="navbar navbar-expand navbar-dark bg-primary px-3">
      <span class="navbar-brand"><i class="bi bi-bank"></i> E-Bank</span>
      <div class="navbar-nav me-auto">
        <a class="nav-link" routerLink="/accounts" routerLinkActive="active">Comptes</a>
        <a class="nav-link" routerLink="/customers" routerLinkActive="active">Clients</a>
        <a class="nav-link" routerLink="/bot" routerLinkActive="active">Chatbot</a>
      </div>
      @if (loading.isLoading()) {
        <div class="spinner-border spinner-border-sm text-light me-3" role="status"></div>
      }
      <span class="navbar-text">Elmehdi TACHTOUKT</span>
    </nav>
    <main class="container py-3"><router-outlet /></main>
  `,
})
export class App {
  protected readonly loading = inject(LoadingService);
}
