import {Injectable} from '@angular/core';
import {LoggerService} from '@lc-logger-service';
import {ReceiptDetailApiService} from './receipt-detail-api.service';
import {ReceiptDetail} from '../../models/receipt-detail.model';
import {Observable, of, Subject} from 'rxjs';
import {Receipt} from '../../models/receipt.model';
import {ReceiptDetailTabNames} from '../../enums/receipt-detail-tab-names.enum';

export class ReceiptDetailServiceMock {
  public selectedReceipt: Receipt = new Receipt();
  public selectedReceiptDetail: ReceiptDetail = null;
  public receiptDetailActiveTab: ReceiptDetailTabNames = ReceiptDetailTabNames.DISCREPANCY;

  public disableAddDiscrepancySubj: Subject<boolean> = new Subject<boolean>();
  public disableAddDiscrepancy$ = this.disableAddDiscrepancySubj.asObservable();

  public isNewReceiptDetailAndHasBeenSavedAlreadySubj: Subject<boolean> = new Subject<boolean>();
  public isNewReceiptDetailAndHasBeenSavedAlready$ = this.isNewReceiptDetailAndHasBeenSavedAlreadySubj.asObservable();


  public getDisableAddDiscrepancy$() {
    return of(true);
  }
  public createReceiptDetail(receiptDetail: ReceiptDetail): Observable<ReceiptDetail> {
    return of(new ReceiptDetail());
  }

  public getReceiptDetailByDueInId(dueInId: string): Observable<ReceiptDetail> {
    return of(new ReceiptDetail());
  }


}
