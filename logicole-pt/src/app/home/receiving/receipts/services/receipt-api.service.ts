import {Injectable} from '@angular/core';
import {LoggerService} from '@lc-logger-service';
import {HttpClient} from '@angular/common/http';
import {ApiConstants} from '@lc-constants/*';
import {ApiService} from '../../../../services/api.service';
import {LoaderService} from '../../../../services/loader.service';
import {Receipt} from '../../models/receipt.model';
import {Observable, of} from 'rxjs';
import {AuthenticationService} from '@lc-services/*';
import {ReceiptDetail} from '../../models/receipt-detail.model';

@Injectable()
export class ReceiptApiService extends ApiService {

  constructor(logger: LoggerService,
              http: HttpClient,
              authenticationService: AuthenticationService,
              protected loaderService: LoaderService) {
    super(ApiConstants.RECEIPT_API, logger, http, authenticationService, loaderService);
  }

  // public addReceipt(dueInId: string, quantity: number, price: number) {
  //     return this.get('addReceipt?dueInId=' + dueInId + '&quantity=' + quantity + '&price=' + price);
  // }

  public addReceipt(receipt: Receipt): Observable<Receipt> {
    return this.post(`addReceipt`, receipt);
  }

  public getReceiptsByBuyerId(buyerId){
    return this.get('getReceiptsByBuyerId?id=' + buyerId);
  }

  public getDiscrepancyCodes(): Observable<Array<string>> {
    return this.get('getDiscrepancyCodes');
  }
  public getDiscrepancyActionCodes(): Observable<Array<string>> {
    return this.get('getDiscrepancyActionCodes');
  }
 }
