import {Receipt} from '../../models/receipt.model';
import {Observable, of} from 'rxjs';

export class ReceiptServiceMock {
  public addReceipt(receipt: Receipt): Observable<Receipt> {
    return of(new Receipt());
  }

  public getDiscrepancyCodes(): Observable<Array<string>> {
    return of([]);
  }
  public getDiscrepancyActionCodes(): Observable<Array<string>> {
    return of([]);
  }

  public setSelectedReceipt(receipt: Receipt): void {
  }

}
