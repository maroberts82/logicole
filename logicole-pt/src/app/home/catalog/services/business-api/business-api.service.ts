import {Injectable} from '@angular/core';
import {LoggerService} from '@lc-logger-service';
import {HttpClient} from '@angular/common/http';
import {ApiConstants} from '@lc-constants/*';
import {ApiService} from '../../../../services/api.service';
import {LoaderService} from '../../../../services/loader.service';
import {AuthenticationService} from '@lc-services/*';
import {Business} from '../../models/business.model';
import {merge, Observable} from 'rxjs';
import {SimpleSearchResult} from '../../models/simple-search-result.model';
import {SearchInput} from '../../../../models/search-input.model';
import {SearchResult} from '../../../../models/search-result.model';
import {MergeBusinessInfo} from "../../models/merge-business-info.model";

@Injectable(
  {providedIn: 'root'}
)
export class BusinessApiService extends ApiService {
  constructor(logger: LoggerService,
              http: HttpClient,
              authenticationService: AuthenticationService,
              protected loaderService: LoaderService) {
    super(ApiConstants.ABI_API, logger, http, authenticationService, loaderService);
  }

  public getBusinessById(id: string) {
    return this.get('getBusinessById?id=' + id);
  }

  public mergeBusinesses(mergeBusinessInfo: MergeBusinessInfo) {
    return this.post('mergeBusinesses', mergeBusinessInfo);
  }

  public getBusinessesById(ids: string[]) {
    return this.post('getBusinessesByIds', ids);
  }

  public saveBusiness(business: Business) {
    return this.post('saveBusiness', business);
  }

  public deleteBusiness(business: Business) {
    return this.post('deleteBusiness', business);
  }

  public getBusinessSearchResults(searchText: string): Observable<SimpleSearchResult> {
    return this.post('getBusinessSearchResults', searchText);
  }

  public getAllBusinesses() {
    return this.get('getAllBusinesses');
  }

  public getBusinessesNeedingReview() {
    return this.get('getBusinessesNeedingReview');
  }

  public searchForBusinesses(searchInput: SearchInput): Observable<SearchResult<Business>> {
    return this.post('searchForBusinesses', searchInput);
  }

}
