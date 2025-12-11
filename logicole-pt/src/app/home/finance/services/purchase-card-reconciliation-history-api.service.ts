import {Injectable} from '@angular/core';
import {AuthenticationService, LoggerService} from '@lc-services/*';
import {Observable} from 'rxjs';
import {HttpClient} from '@angular/common/http';
import {LoaderService} from '../../../services/loader.service';
import {ApiConstants} from '../../../constants';
import {ApiService} from '../../../services/api.service';
import {ReconciliationHistory} from '../models/reconciliation-history.model';

@Injectable({
  providedIn: 'root'
})
export class PurchaseCardReconciliationHistoryApiService extends ApiService {
  private serviceName: String = 'PurchaseCardReconciliationHistoryApiService';
  constructor(logger: LoggerService,
              http: HttpClient,
              authenticationService: AuthenticationService,
              protected loaderService: LoaderService) {
    super(ApiConstants.PURCHASE_CARD_REGISTER_API, logger, http, authenticationService, loaderService);
    this.logger.debug(`${this.serviceName} - Start`);
  }

  public getReconciliationHistories(purchaseCardRegisterId: string): Observable<ReconciliationHistory[]> {
    return this.get(`getReconciliationHistories?purchaseCardRegisterId=${purchaseCardRegisterId}`);
  }

  public voidReconciliationHistory(reconciliationHistoryId: string): Observable<ReconciliationHistory> {
    return this.get(`voidReconciliationHistory?reconciliationHistoryId=${reconciliationHistoryId}`);
  }
}
