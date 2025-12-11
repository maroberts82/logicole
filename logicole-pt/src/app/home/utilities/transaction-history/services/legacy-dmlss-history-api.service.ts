import {HttpClient} from '@angular/common/http';
import {Injectable} from '@angular/core';
import {LoggerService} from '@lc-logger-service';
import {AuthenticationService} from '@lc-services/*';
import {LoaderService} from '../../../../services/loader.service';
import {ApiConstants} from '@lc-constants/*';
import {ApiService} from '../../../../services/api.service';
import {SearchInput} from '../../../../models/search-input.model';
import {SearchResult} from '../../../../models/search-result.model';
import {Observable} from 'rxjs';
import {LegacyMaterialManagementHistory} from '../models/archive-models/legacy-material-management-history-data.model';
import {LegacyTransactionCode} from '../models/archive-models/legacy-transaction-code.model';
import {EquipmentArchiveTransactions} from '../models/archive-models/equipment-archive-transactions.model';
import {ArchiveOrganization} from '../models/archive-models/archive-organization.model';
import {TransactionHistorySearchInput} from '../models/transaction-history-search-input.model';

@Injectable({
  providedIn: 'root'
})
export class LegacyDmlssHistoryApiService extends ApiService {

  constructor(logger: LoggerService,
              http: HttpClient,
              authenticationService: AuthenticationService,
              protected loaderService: LoaderService) {
    super(ApiConstants.LEGACY_DMLSS_HISTORY_API, logger, http, authenticationService, loaderService);
  }

  public findArchiveECNsByTransactionSerial(transactionSerial: string, dodaac: string, documentNumber: string): Observable<Array<EquipmentArchiveTransactions>> {
    return this.get('findArchiveECNsByTransactionSerial?transactionSerial=' + transactionSerial + '&dodaac=' + dodaac + '&documentNumber=' + documentNumber);
  }

  public getEquipmentArchiveTransactionsSearchResults(searchInput: any): Observable<SearchResult<EquipmentArchiveTransactions>> {
    return this.post('getEquipmentArchiveTransactionsSearchResults', searchInput);
  }

  public getMaterialManagementHistorySearchResults(searchInput: TransactionHistorySearchInput): Observable<SearchResult<LegacyMaterialManagementHistory>> {
    return this.post('getMaterielManagementArchiveTransactionsSearchResults', searchInput);
  }

  public getMaterielManagementArchiveTransactionDetailResultById(id: string): Observable<LegacyMaterialManagementHistory> {
    return this.post(`getMaterielManagementArchiveTransactionDetailResultById?id=${id}`, null);
  }

  public getLegacyTransactionCode(code: string): Observable<LegacyTransactionCode> {
    return this.get('findTransactionCodeByCode?transactionCode=' + code);
  }

  public getArchiveOrganizationByIdentifier(identifier: string): Observable<ArchiveOrganization>  {
    return this.get('getArchiveOrganizationByIdentifier?identifier=' + identifier);
  }
}
