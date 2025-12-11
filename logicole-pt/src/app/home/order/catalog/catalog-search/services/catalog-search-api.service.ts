import { Injectable } from '@angular/core';
import {LoggerService} from '@lc-logger-service';
import {HttpClient} from '@angular/common/http';
import {ApiConstants} from '@lc-constants/*';
import {ApiService} from '../../../../../services/api.service';
import {LoaderService} from '../../../../../services/loader.service';
import {AuthenticationService} from '@lc-services/*';

@Injectable(
  {providedIn: 'root'}
)
export class CatalogSearchApiService extends ApiService{

    constructor(logger: LoggerService,
                http: HttpClient,
                authenticationService: AuthenticationService,
                protected loaderService: LoaderService) {
        super(ApiConstants.OFFER_API, logger, http, authenticationService, loaderService);
    }

    public getMyBuyerList() {
        return this.get('getMyBuyerList');
    }

    public getItemDetails(id: string) {
        return this.get('getItemDetails?id=' + id);
    }

    public textSearchOffer(siteId: string, searchString: string) {
      const action: string = 'textSearchOffer?siteId=' + siteId + '&searchString=' + searchString;
      return this.get(action);
    }

    public getPackageUnitList() {
      return this.get('getPackageUnitList');
   }

}
