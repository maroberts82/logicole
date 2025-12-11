import {Injectable} from '@angular/core';
import {LoggerService} from '@lc-logger-service';
import {ReceiptApiService} from './receipt-api.service';
import {Receipt} from '../../models/receipt.model';
import {Observable} from 'rxjs';
import {Attachment, MessageBoxConfiguration, Note} from '@lc-app-models';
import {ReceiptDetail} from '../../models/receipt-detail.model';
import {ReceiptDetailTabNames} from '../../enums/receipt-detail-tab-names.enum';



@Injectable()
export class ReceiptService {

  public selectedReceipt: Receipt = new Receipt();
  public receiptDetailActiveTab: ReceiptDetailTabNames = ReceiptDetailTabNames.DISCREPANCY;
  public discrepancyActionCodes: Array<string> = [];
  public discrepancyCodes: Array<string> = [];

  constructor(private logger: LoggerService,
              private receiptApiService: ReceiptApiService) {

  }
  // public addReceipt(dueInId, quantity, price) {
  //   return this.receiptApiService.addReceipt(dueInId, quantity, price);
  // }

  public addReceipt(receipt) {
    return this.receiptApiService.addReceipt(receipt);
  }

  public getDiscrepancyCodes(): Observable<Array<string>> {
    return this.receiptApiService.getDiscrepancyCodes();
  }

  public getDiscrepancyActionCodes(): Observable<Array<string>> {
    return this.receiptApiService.getDiscrepancyActionCodes();
  }

  public setSelectedReceipt(receipt: Receipt): void {
    this.selectedReceipt = receipt;
  }

}
