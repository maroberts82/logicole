import {Observable, of} from 'rxjs';
import {Receipt} from '../../models/receipt.model';
import {DueIn} from '../../models/duein.model';
import {SearchInput} from '../../../../models/search-input.model';

export class DueInApiServiceMock {
  public addReceipt(receipt: Receipt): Observable<Receipt> {
    return of(new Receipt());
  }

  public getDueInsByBuyerId(buyerId: string): Observable<Array<DueIn>> {
    return of([]);
  }

  public getAllDueIns(): Observable<Array<DueIn>> {
    return of([]);
  }

  public getReceiptsByBuyerId(buyerId: string): Observable<Array<Receipt>> {
    return of([]);
  }

  public getDueInSearchResults(buyerId: string, searchInput: SearchInput): Observable<Array<DueIn>> {
    return of([]);
  }

  public processSelectedReceipts(receipts: Receipt[]): Observable<Receipt[]> {
    return of ([]);
  }
}
