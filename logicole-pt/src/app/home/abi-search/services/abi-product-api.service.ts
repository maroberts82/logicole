import {Injectable} from '@angular/core';
import {ApiService} from '../../../services/api.service';
import {LoggerService} from '@lc-logger-service';
import {HttpClient} from '@angular/common/http';
import {AuthenticationService} from '../../../services/core';
import {LoaderService} from '../../../services/loader.service';
import {ApiConstants} from '../../../constants';
import {Observable} from 'rxjs';
import {SiteCatalogItem} from '../models/site-catalog-item';

@Injectable()
export class AbiProductApiService extends ApiService {
  private serviceName: string = 'AbiProductService';

  constructor(logger: LoggerService, http: HttpClient, authenticationService: AuthenticationService, protected loaderService: LoaderService) {
    super(ApiConstants.PRODUCT_API, logger, http, authenticationService, loaderService);
    this.logger.debug(`${this.serviceName} - Start`);
  }

  public getSiteCatalogByEnterpriseId(site: string, identifier: string): Observable<SiteCatalogItem[]> {
    return this.get(`getSiteCatalogByEnterpriseId?siteId=${site}&enterpriseProductIdentifier=${identifier}`);
  }

  public getSiteCatalogByProductId(site: string, identifier: string): Observable<SiteCatalogItem[]> {
    return this.get(`getSiteCatalogByProductId?siteId=${site}&productSeqId=${identifier}`);
  }

}
