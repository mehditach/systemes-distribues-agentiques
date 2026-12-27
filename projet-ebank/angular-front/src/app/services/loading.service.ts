import { Injectable, computed, signal } from '@angular/core';

/** Compte les requêtes en cours pour afficher le spinner. */
@Injectable({ providedIn: 'root' })
export class LoadingService {
  private readonly pending = signal(0);
  readonly isLoading = computed(() => this.pending() > 0);

  start() {
    this.pending.update((n) => n + 1);
  }

  stop() {
    this.pending.update((n) => n - 1);
  }
}
