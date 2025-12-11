import {Injectable} from '@angular/core';
import {LoggerService} from '@lc-logger-service';
import {HttpClient} from '@angular/common/http';
import {AuthenticationService} from '@lc-services/*';
import {LoaderService} from '../../../services/loader.service';
import {ApiConstants} from '@lc-constants/*';
import {ApiService} from '../../../services/api.service';
import {Observable} from 'rxjs';

@Injectable({ providedIn: 'root' })
export class MmcApiService extends ApiService {
  private serviceName: string = 'AbiProductService';

  constructor(logger: LoggerService,
              http: HttpClient,
              authenticationService: AuthenticationService,
              protected loaderService: LoaderService) {
    super(ApiConstants.PRODUCT_API, logger, http, authenticationService, loaderService);
    this.logger.debug(`${this.serviceName} - Start`);
  }

  public getMmcItems(
    customerId: string,
    manufacturerName: string,
    manufacturerCatalogNumber: string,
    itemNumber: string,
    ndc: string,
    itemDescription: string,
    pvon: string,
    ecatItemId: number
  ): Observable<any> {
    return this.get
      (
        `getMmcItems?customerId=${customerId}&manufacturerName=${manufacturerName}&manufacturerCatalogNumber=${manufacturerCatalogNumber}&itemNumber=${itemNumber}&ndc=${ndc}&itemDescription=${itemDescription}&pvon=${pvon}&ecatItemId=${ecatItemId}`
      );

   }
}
