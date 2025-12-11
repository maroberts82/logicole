import {Observable, of} from 'rxjs';
import {Receipt} from '../../models/receipt.model';
import {DueIn} from '../../models/duein.model';
import {SearchCriterion} from '../../../../models/search-criterion.model';
import {SearchInput} from '../../../../models/search-input.model';

export class DueInServiceMock {
  public addReceipt(receipt: Receipt): Observable<Receipt> {
    return of(new Receipt());
  }

  public getAllDueIns(): Observable<Array<DueIn>> {
    return of([]);
  }

  public getDueInsByBuyerId(buyerId: string): Observable<Array<DueIn>>  {
    return of([]);
  }

  public getDueInSearchResults(searchText: string, buyerId: string, searchCriteria: SearchCriterion[]): Observable<Array<DueIn>> {
    return of([]);
  }
}
