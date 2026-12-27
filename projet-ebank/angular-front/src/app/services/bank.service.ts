import { HttpClient, HttpDownloadProgressEvent, HttpEventType } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable, filter, map } from 'rxjs';
import { AccountOperation, BankAccount, Customer } from '../models/bank.model';

/** Toutes les requêtes passent par la passerelle. */
const GATEWAY = 'http://localhost:9999';

@Injectable({ providedIn: 'root' })
export class BankService {
  private readonly http = inject(HttpClient);

  accounts(): Observable<BankAccount[]> {
    return this.http.get<BankAccount[]>(`${GATEWAY}/ebank-service/accounts`);
  }

  operations(accountId: string): Observable<AccountOperation[]> {
    return this.http.get<AccountOperation[]>(`${GATEWAY}/ebank-service/accounts/${accountId}/operations`);
  }

  createAccount(account: { customerId: number; balance: number; type: string }) {
    return this.http.post<BankAccount>(`${GATEWAY}/ebank-service/accounts`, account);
  }

  customers(): Observable<Customer[]> {
    return this.http.get<Customer[]>(`${GATEWAY}/customer-service/customers`);
  }

  /** Renvoie le texte reçu jusqu'ici, à chaque nouveau morceau de la réponse. */
  ask(query: string, conversation: string): Observable<string> {
    return this.http
      .get(`${GATEWAY}/ebank-chatbot-service/chat/stream`, {
        params: { query, conversation },
        responseType: 'text',
        observe: 'events',
        reportProgress: true,
      })
      .pipe(
        map((event) => {
          if (event.type === HttpEventType.DownloadProgress) {
            return (event as HttpDownloadProgressEvent).partialText ?? '';
          }
          return event.type === HttpEventType.Response ? (event.body ?? '') : null;
        }),
        filter((text) => text !== null),
      );
  }
}
