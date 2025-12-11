import {Injectable} from '@angular/core';
import {Observable, of} from 'rxjs';
import {Business} from '../../models/business.model';
import {SimpleSearchResult} from '../../models/simple-search-result.model';
import {SearchInput} from '../../../../models/search-input.model';
import {SearchResult} from '../../../../models/search-result.model';
import {MergeBusinessInfo} from "../../models/merge-business-info.model";

@Injectable()
export class BusinessApiServiceMock {
  public loadDropDownLists(): void {

  }

  public getBusinessById() {
    return of([new Business()]);
  }

  public mergeBusinesses(mergeBusinessInfo: MergeBusinessInfo) {
    return of();
  }

  public saveBusiness(business: Business) {
    return of();
  }

  public deleteBusiness(business: Business) {
    return of();
  }

  public getBusinessSearchResults(searchText: string): Observable<SimpleSearchResult> {
    return of();
  }

  public getAllBusinesses() {
    return of();
  }

  public getBusinessesNeedingReview() {
    return of();
  }

  public searchForBusinesses(searchInput: SearchInput): Observable<SearchResult<Business>> {
    return of();
  }


}
