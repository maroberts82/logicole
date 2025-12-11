import {Observable, of, Subject} from 'rxjs';
import {ReconciliationHistory} from '../models/reconciliation-history.model';

export class PurchaseCardReconciliationHistoryServiceMock {
  public getReconciliationHistories(purchaseCardRegisterId: string, destroy$: Subject<boolean>): Observable<ReconciliationHistory[]> {
    return of([new ReconciliationHistory()]);
  }

  public voidReconciliationHistory(reconciliationHistoryId: string, destroy$: Subject<boolean>): Observable<ReconciliationHistory> {
    return of(new ReconciliationHistory());
  }
}
