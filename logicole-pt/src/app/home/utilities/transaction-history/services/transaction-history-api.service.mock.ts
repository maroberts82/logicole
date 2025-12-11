import {Observable, of} from 'rxjs';
import {BusinessEventHistory} from '../models/business-event-history.model';
export class TransactionHistoryApiServiceMock {
  constructor() { }

  public getTransactionHistory(subsystem: string, search: string): Observable<BusinessEventHistory[]> {
    return of([]);
  }

  public getTransactionHistoryServices(): Observable<string[]> {
    return of([]);
  }
}
