import {Injectable} from '@angular/core';
import {LoaderService} from '../../../../../services/loader.service';
import {ApiService} from '../../../../../services/api.service';
import {AuthenticationService, LoggerService} from '@lc-services/*';
import {ApiConstants} from '@lc-constants/*';
import {HttpClient} from '@angular/common/http';
import {EhrSearchCriteria} from '../../models/ehr-search-criteria.model';
import {Observable} from 'rxjs';
import {AbiCatalogRecord} from '../models/abi-catalog-record.model';

@Injectable()
export class AbiCatalogApiService extends ApiService {

  constructor(authenticationService: AuthenticationService, http: HttpClient, logger: LoggerService, loaderService: LoaderService) {
    super(ApiConstants.ABI_CATALOG_API, logger, http, authenticationService, loaderService);
  }

  public findByEHRSearchCriteria(ehrSearchCriteria: EhrSearchCriteria): Observable<Array<AbiCatalogRecord>> {
    return this.post('findByEHRSearchCriteria', ehrSearchCriteria);
  }
}
