import {Observable, of} from 'rxjs';
import {PurchaseCardRegister} from '../models/purchase-card-register.model';
import {ReconciliationPeriod} from '../models/reconciliation-period.model';


export class PurchaseCardRegisterApiServiceMock {
  public getRegisterForPeriod(purchaseCardId: string, periodId: string): Observable<PurchaseCardRegister[]> {
    return of([]);
  }

  public getCurrentReconciliationPeriod(purchaseCardId: string): Observable<ReconciliationPeriod> {
    return of();
  }

  public getReconciliationPeriods(purchaseCardId: string): Observable<ReconciliationPeriod[]> {
    return of([]);
  }

  public dispute(registerId: string, statementAmount: number): Observable<PurchaseCardRegister> {
    return of();
  }

  public reconcile(registerId: string, statementAmount: number): Observable<PurchaseCardRegister> {
    return of();
  }

}
