import {Injectable} from '@angular/core';
import {LoggerService} from '@lc-services/*';
import {Observable, Subject} from 'rxjs';
import {takeUntil} from 'rxjs/operators';
import {PurchaseCardReconciliationHistoryApiService} from './purchase-card-reconciliation-history-api.service';
import {ReconciliationHistory} from '../models/reconciliation-history.model';

@Injectable({
  providedIn: 'root'
})
export class PurchaseCardReconciliationHistoryService {
  private serviceName: String = 'PurchaseCardReconciliationHistoryService';
  constructor(private logger: LoggerService,
              private purchaseCardReconciliationHistoryApiService: PurchaseCardReconciliationHistoryApiService) {
    this.logger.info(`${this.serviceName} - Start`);
  }

  public getReconciliationHistories(purchaseCardRegisterId: string, destroy$: Subject<boolean>): Observable<ReconciliationHistory[]> {
    return this.purchaseCardReconciliationHistoryApiService.getReconciliationHistories(purchaseCardRegisterId)
      .pipe(
        takeUntil(destroy$)
      );
  }

  public voidReconciliationHistory(reconciliationHistoryId: string, destroy$: Subject<boolean>): Observable<ReconciliationHistory> {
    return this.purchaseCardReconciliationHistoryApiService.voidReconciliationHistory(reconciliationHistoryId)
      .pipe(
        takeUntil(destroy$)
      );
  }
}
