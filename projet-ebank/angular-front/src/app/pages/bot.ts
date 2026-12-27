import { Component, inject, signal } from '@angular/core';
import { MarkdownComponent } from 'ngx-markdown';
import { BankService } from '../services/bank.service';

interface Message {
  question: string;
  answer: string;
}

@Component({
  selector: 'app-bot',
  imports: [MarkdownComponent],
  template: `
    <h4>Chatbot</h4>
    @for (m of messages(); track $index) {
      <div class="text-end mb-1"><span class="badge text-bg-primary fs-6 text-wrap">{{ m.question }}</span></div>
      <div class="card mb-3"><div class="card-body py-2">
        @if (m.answer) { <markdown [data]="m.answer" /> } @else { <span class="text-muted">Réflexion…</span> }
      </div></div>
    }
    <form class="input-group" (submit)="send($event, input)">
      <input #input class="form-control" placeholder="Posez votre question" [disabled]="busy()" />
      <button class="btn btn-primary" [disabled]="busy()"><i class="bi bi-send"></i> Envoyer</button>
    </form>
  `,
})
export class Bot {
  private readonly bank = inject(BankService);
  private readonly conversation = 'web-' + crypto.randomUUID();

  protected readonly messages = signal<Message[]>([]);
  protected readonly busy = signal(false);

  send(event: Event, input: HTMLInputElement) {
    event.preventDefault();
    const question = input.value.trim();
    if (!question) return;
    input.value = '';
    this.busy.set(true);
    this.messages.update((list) => [...list, { question, answer: '' }]);
    this.bank.ask(question, this.conversation).subscribe({
      next: (answer) => this.replaceLast({ question, answer }),
      error: () => {
        this.replaceLast({ question, answer: 'Le chatbot ne répond pas.' });
        this.busy.set(false);
      },
      complete: () => this.busy.set(false),
    });
  }

  private replaceLast(message: Message) {
    this.messages.update((list) => [...list.slice(0, -1), message]);
  }
}
