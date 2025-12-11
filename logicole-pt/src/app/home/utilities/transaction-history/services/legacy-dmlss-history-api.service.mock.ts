import {SearchInput} from '../../../../models/search-input.model';
import {SearchResult} from '../../../../models/search-result.model';
import {Observable, of} from 'rxjs';
import {LegacyMaterialManagementHistory} from '../models/archive-models/legacy-material-management-history-data.model';
import {LegacyTransactionCode} from '../models/archive-models/legacy-transaction-code.model';
import {EquipmentArchiveTransactions} from '../models/archive-models/equipment-archive-transactions.model';
import {ArchiveOrganization} from '../models/archive-models/archive-organization.model';

export class LegacyDmlssHistoryApiServiceMock {

  constructor() {
  }

  public findArchiveECNsByTransactionSerial(transactionSerial: string): Observable<Array<EquipmentArchiveTransactions>> {
    return of();
  }

  public getEquipmentArchiveTransactionsSearchResults(searchInput: SearchInput): Observable<SearchResult<EquipmentArchiveTransactions>> {
    return of();
  }

  public getMaterialManagementHistorySearchResults(searchInput: SearchInput): Observable<SearchResult<LegacyMaterialManagementHistory>> {
    return of();
  }

  public findLegacyMaterialManagementHistoryById(id: string): Observable<LegacyMaterialManagementHistory> {
    return of();
  }

  public getLegacyTransactionCode(code: string): Observable<LegacyTransactionCode> {
    return of();
  }

  public getArchiveOrganizationByIdentifier(identifier: string): Observable<ArchiveOrganization> {
    return of();
  }
}
