export interface Customer {
  id: number;
  name: string;
  email: string;
}

export interface BankAccount {
  id: string;
  createdAt: string;
  balance: number;
  type: 'CURRENT_ACCOUNT' | 'SAVING_ACCOUNT';
  customerId: number;
}

export interface AccountOperation {
  id: number;
  date: string;
  type: 'CREDIT' | 'DEBIT';
  amount: number;
  label: string;
}
