import {Injectable} from '@angular/core';
import {LoggerService} from '@lc-logger-service';
import {Observable} from 'rxjs';
import {PurchaseCardRegisterApiService} from './purchase-card-register-api.service';
import {PurchaseCardRegister} from '../models/purchase-card-register.model';
import {ReconciliationPeriod} from '../models/reconciliation-period.model';

@Injectable({
  providedIn: 'root'
})

export class PurchaseCardRegisterService {
  private serviceName: String = 'FinanceService';
  constructor(private logger: LoggerService,
              private purchaseCardRegisterApiService: PurchaseCardRegisterApiService) {
    this.logger.info(`${this.serviceName} - Start`);
  }

  public getRegisterForPeriod(purchaseCardId: string, periodId: string): Observable<PurchaseCardRegister[]> {
    return this.purchaseCardRegisterApiService.getRegisterForPeriod(purchaseCardId, periodId);
  }

  public getCurrentReconciliationPeriod(purchaseCardId: string): Observable<ReconciliationPeriod> {
    return this.purchaseCardRegisterApiService.getCurrentReconciliationPeriod(purchaseCardId);
  }

  public getReconciliationPeriods(purchaseCardId: string): Observable<ReconciliationPeriod[]> {
    return this.purchaseCardRegisterApiService.getReconciliationPeriods(purchaseCardId);
  }

  public dispute(registerId: string, amount: number): Observable<PurchaseCardRegister> {
    return this.purchaseCardRegisterApiService.dispute(registerId, amount);
  }

  public reconcile(registerId: string, statementAmount: number): Observable<PurchaseCardRegister> {
    return this.purchaseCardRegisterApiService.reconcile(registerId, statementAmount);
  }
}
