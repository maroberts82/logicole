import { Injectable } from '@angular/core';
import {LoggerService} from '@lc-logger-service';
import {HttpClient} from '@angular/common/http';
import {ApiConstants} from '@lc-constants/*';
import {ApiService} from '../../../../services/api.service';
import {LoaderService} from '../../../../services/loader.service';
import {AuthenticationService} from '@lc-services/*';
import {SearchInput} from '../../../../models/search-input.model';
import {EnterpriseSourcing} from '../../models/enterprise-sourcing.model';
import {Observable} from 'rxjs';

@Injectable(
  {providedIn: 'root'}
)
export class EnterpriseSourcingSearchApiService extends ApiService{

  constructor(logger: LoggerService,
              http: HttpClient,
              authenticationService: AuthenticationService,
              protected loaderService: LoaderService) {
    super(ApiConstants.ENTERPRISE_SOURCING_API, logger, http, authenticationService, loaderService);
  }

  public getEnterpriseSourcingSearchResults(searchInput: SearchInput) {
    return this.post('getEnterpriseSourcingSearchResults', searchInput);
  }

  public getEnterpriseSourcingById(id: string) {
    return this.get('getById?id=' + id);
  }

  public getEnterpriseSourcingByItemId(itemId: string) {
    return this.get('getEnterpriseSourcingByItemId?itemId=' + itemId);
  }

  public getEnterpriseSourcingByIds(enterpriseSourcingIds: string[]): Observable<EnterpriseSourcing[]> {
    return this.post('findByIds', enterpriseSourcingIds, false);
  }

  public getPackageUnitList() {
    return this.get('getPackageUnitList');
  }

  public updateEnterpriseSourcing(enterpriseSourcing: EnterpriseSourcing) {
    return this.post('updateEnterpriseSourcing', enterpriseSourcing);
  }

}
