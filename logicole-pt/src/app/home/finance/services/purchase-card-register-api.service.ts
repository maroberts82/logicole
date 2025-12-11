import {ApiService} from '../../../services/api.service';
import {Injectable} from '@angular/core';
import {Observable} from 'rxjs';
import {LoggerService} from '@lc-logger-service';
import {HttpClient} from '@angular/common/http';
import {AuthenticationService} from '@lc-services/*';
import {LoaderService} from '../../../services/loader.service';
import {ApiConstants} from '@lc-constants/*';
import {PurchaseCardRegister} from '../models/purchase-card-register.model';
import {ReconciliationPeriod} from '../models/reconciliation-period.model';

@Injectable({
  providedIn: 'root'
})

export class PurchaseCardRegisterApiService extends ApiService {
  constructor(logger: LoggerService,
              http: HttpClient,
              authenticationService: AuthenticationService,
              protected loaderService: LoaderService) {
    super(ApiConstants.PURCHASE_CARD_REGISTER_API, logger, http, authenticationService, loaderService);
  }

  public getRegisterForPeriod(purchaseCardId: string, periodId: string): Observable<PurchaseCardRegister[]> {
    return this.get('getRegisterForPeriod?purchaseCardId=' + purchaseCardId + '&periodId=' + periodId);
  }

  public getCurrentReconciliationPeriod(purchaseCardId: string): Observable<ReconciliationPeriod> {
    return this.get('getCurrentReconciliationPeriod?purchaseCardId=' + purchaseCardId);
  }

  public getReconciliationPeriods(purchaseCardId: string): Observable<ReconciliationPeriod[]> {
    return this.get('getReconciliationPeriods?purchaseCardId=' + purchaseCardId);
  }

  public dispute(registerId: string, amount: number): Observable<PurchaseCardRegister> {
    return this.get('disputeRegister?registerId=' + registerId + '&amount=' + amount);
  }

  public reconcile(registerId: string, amount: number): Observable<PurchaseCardRegister> {
    return this.get('reconcile?registerId=' + registerId + '&amount=' + amount);
  }
}
