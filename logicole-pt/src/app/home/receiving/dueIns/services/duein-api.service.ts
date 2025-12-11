import { Injectable } from '@angular/core';
import {LoggerService} from '@lc-services/*';
import {HttpClient} from '@angular/common/http';
import {AuthenticationService} from '@lc-services/*';
import {ApiConstants} from '@lc-constants/*';
import {ApiService} from '../../../../services/api.service';
import {LoaderService} from '../../../../services/loader.service';
import {Observable} from 'rxjs/index';
import {DueIn} from '../../models/duein.model';
import {Receipt} from '../../models/receipt.model';
import {SearchInput} from '../../../../models/search-input.model';

@Injectable(
  {providedIn: 'root'}
)
export class DueInApiService extends ApiService{

    constructor(logger: LoggerService,
                http: HttpClient,
                authenticationService: AuthenticationService,
                protected loaderService: LoaderService) {
        super(ApiConstants.DUE_IN_API, logger, http, authenticationService, loaderService);

    }

    public addReceipt(receipt: Receipt): Observable<Receipt> {
      return this.post(`addReceipt`, receipt);
    }

    public getDueInsByBuyerId(buyerId): Observable<Array<DueIn>> {
        return this.get('getDueInsByBuyerId?id=' + buyerId);
    }

    public getAllDueIns() {
        return this.get('getAllDueIns');
    }

    public getReceiptsByBuyerId(buyerId) {
        return this.get('getReceiptsByBuyerId?id=' + buyerId);
    }

    public getDueInSearchResults(buyerId: string, scannerInput: boolean, searchInput: SearchInput) {
        return this.post(`getDueInSearchResults?buyerId=${buyerId}&scannerInput=${scannerInput}`, searchInput);
    }

    public processSelectedReceipts(receipts: Receipt[]): Observable<Receipt[]> {
      return this.post(`processSelectedReceipts`, receipts);
    }

}
