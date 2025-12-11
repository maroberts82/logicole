import {ApiConstants} from '@lc-constants/*';
import {HttpClient} from '@angular/common/http';
import {Injectable} from '@angular/core';
import {Observable} from 'rxjs';

import {ApiService} from '../../../../services/api.service';
import {AuthenticationService} from '@lc-services/*';
import {LoaderService} from '../../../../services/loader.service';
import {LoggerService} from '@lc-logger-service';

import {SearchInput} from '../../../../models/search-input.model';
import {SearchResult} from '../../../../models/search-result.model';
import {BusinessEventHistory} from '../models/business-event-history.model';

@Injectable({
  providedIn: 'root'
})
export class TransactionHistoryApiService extends ApiService {

  constructor(logger: LoggerService,
              http: HttpClient,
              authenticationService: AuthenticationService,
              protected loaderService: LoaderService) {
    super(ApiConstants.TRANSACTION_HISTORY_API, logger, http, authenticationService, loaderService);
  }

  public searchTransactionHistory(subsystem: string, search: string): Observable<BusinessEventHistory[]> {
    return this.get('searchBusinessEventHistory?subsystem=' + subsystem + '&searchString=' + search);
  }

  public getTransactionHistoryServices(): Observable<string[]> {
    return this.get('getBusinessEventHistoryServices');
  }

  public getTransactionHistorySearchResults(subsystem: string, searchInput: SearchInput): Observable<SearchResult<BusinessEventHistory>> {
    return this.post('getTransactionHistorySearchResults?subsystem=' + subsystem, searchInput);
  }

  public getBusinessEventById(id: string, area: string): Observable<BusinessEventHistory> {
    return this.get('getBusinessEventById?id=' + id + '&area=' + area);
  }
}
