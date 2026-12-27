import { Component, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { ApiService } from '../api.service';

@Component({
  selector: 'app-chat',
  imports: [FormsModule],
  template: `
    <h1>Assistant IA</h1>
    @for (m of messages(); track $index) {
      <p class="bulle" [class.moi]="m.moi">{{ m.texte }}</p>
    }
    @if (attente()) { <p class="bulle">L'assistant réfléchit…</p> }
    <form (ngSubmit)="envoyer()">
      <input name="question" [(ngModel)]="question" placeholder="Ex. : Quel est le total de la facture du client Amine ?">
      <button [disabled]="attente()">Envoyer</button>
    </form>
  `,
})
export class ChatComponent {
  private api = inject(ApiService);
  private conversation = 'angular-' + Date.now();

  question = '';
  messages = signal<{ texte: string; moi: boolean }[]>([]);
  attente = signal(false);

  envoyer() {
    const texte = this.question.trim();
    if (!texte || this.attente()) return;
    this.ajouter(texte, true);
    this.question = '';
    this.attente.set(true);
    this.api.discuter(texte, this.conversation).subscribe({
      next: reponse => { this.ajouter(reponse, false); this.attente.set(false); },
      error: () => { this.ajouter("L'assistant ne répond pas.", false); this.attente.set(false); },
    });
  }

  private ajouter(texte: string, moi: boolean) {
    this.messages.update(liste => [...liste, { texte, moi }]);
  }
}
