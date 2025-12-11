import { Injectable } from '@angular/core';
import {ApiService} from '../../../../services/api.service';
import {LoggerService} from '@lc-logger-service';
import {ApiConstants} from '@lc-constants/*';
import {HttpClient} from '@angular/common/http';
import {LoaderService} from '../../../../services/loader.service';
import {AuthenticationService} from '@lc-services/*';


@Injectable({
  providedIn: 'root'
})
export class FulfillmentActivityApiService extends ApiService  {

  constructor(logger: LoggerService,
              http: HttpClient,
              authenticationService: AuthenticationService,
              loaderService: LoaderService) {
    super(ApiConstants.FULFILLMENT_API, logger, http, authenticationService, loaderService);
  }

  public getFulfillmentActivity(inventoryOwnerId: string) {
    return this.get('getFulfillmentActivity?inventoryOwnerId=' + inventoryOwnerId);
  }
}
