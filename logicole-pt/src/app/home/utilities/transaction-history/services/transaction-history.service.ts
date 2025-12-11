import {Injectable} from '@angular/core';
import {AreaType} from '../models/area-type';
import {ETransactionType} from '../models/e-transaction-type';
import {AreaConstants} from '../models/area-constants';
import {TransactionHistoryApiService} from './transaction-history-api.service';
import {UtilService} from '../../../../services/util.service';
import {of} from 'rxjs';

@Injectable({
  providedIn: 'root'
})
export class TransactionHistoryService {

  public selectionList: AreaType[] = [];

  constructor(private transactionHistoryApiService: TransactionHistoryApiService,
              private utilService: UtilService) {
  }

  public getArchiveTransactionAreas() {
    // TODO: Get from the BT?
    this.selectionList.push(new AreaType(ETransactionType.ARCHIVE, AreaConstants.EQUIPMENT));
    this.selectionList.push(new AreaType(ETransactionType.ARCHIVE, AreaConstants.MATERIAL_MANAGEMENT));
  }

  public getServiceSelections(transactionType: ETransactionType) {
    return this.selectionList?.filter(t => t.type === transactionType);
  }

  public getReversalDisplayData(reversalOfBusinessEventId: string): string {
    let isReversal: string = 'No';
    if (!this.utilService.isNullOrEmpty(reversalOfBusinessEventId)) {
      isReversal = 'Yes';
    }
    return isReversal;
  }

  public getAsyncCall() {
    return of(true);
  }

}
