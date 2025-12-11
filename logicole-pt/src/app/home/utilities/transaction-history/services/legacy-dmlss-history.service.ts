import {Injectable} from '@angular/core';
import {LegacyDmlssHistoryApiService} from './legacy-dmlss-history-api.service';
import {SearchInput} from '../../../../models/search-input.model';
import {TransactionHistorySearchInput} from '../models/transaction-history-search-input.model';

@Injectable({
  providedIn: 'root'
})
export class LegacyDmlssHistoryService {

  constructor(private legacyDmlssHistoryApiService: LegacyDmlssHistoryApiService) { }


  public getMaterialManagementHistorySearchResults(searchInput: TransactionHistorySearchInput) {
    return this.legacyDmlssHistoryApiService.getMaterialManagementHistorySearchResults(searchInput);
  }

  public getEquipmentArchiveTransactionsSearchResults(searchText: string, searchCriteria: any[]) {
    const searchInput = {
      'queryString': searchText,
      'filters': searchCriteria,
      'searchWithinResults': [],
      'operator': 'and'
    };
    return this.legacyDmlssHistoryApiService.getEquipmentArchiveTransactionsSearchResults(searchInput);
  }

  public getArchiveOrgDisplayName(name: string, identifier: string): string{
    let displayName: string = "";
    if (name && identifier){
      displayName  = `${name} / ${identifier}`;
    } else if (identifier && !name){
      displayName  = identifier;
    } else if (!identifier && name){
      displayName  = name;
    }
    return displayName;
  }

}
