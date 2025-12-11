import {Injectable} from '@angular/core';
import {AreaType} from '../models/area-type';
import {ETransactionType} from '../models/e-transaction-type';
import {of, Subject} from 'rxjs';
import {newArray} from '@angular/compiler/src/util';

@Injectable({
  providedIn: 'root'
})
export class TransactionHistoryServiceMock {

  private destroy$: Subject<boolean> = new Subject<boolean>();

  public selectionList: Array<AreaType> = new Array<AreaType>();

  constructor() {
  }

  public getAsyncCall() {
    return of(true);
  }

  public getArchiveTransactionAreas() {
  }

  public getLiveTransactionAreas() {
    return of();
  }

  public getServiceSelections(transactionType: ETransactionType) {
    return of();
  }

  public getReversalDisplayData(reversalOfBusinessEventId: string): string {
    return 'No';
  }

}
