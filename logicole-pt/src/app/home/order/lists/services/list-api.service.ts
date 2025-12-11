import { Injectable } from '@angular/core';
import {ApiConstants} from '@lc-constants/*';
import {LoggerService} from '@lc-logger-service';
import {HttpClient} from '@angular/common/http';
import {ApiService} from '../../../../services/api.service';
import {LoaderService} from '../../../../services/loader.service';
import {AuthenticationService} from '@lc-services/*';

@Injectable(
  {providedIn: 'root'}
)
export class ListApiService extends ApiService {

  constructor(logger: LoggerService,
              http: HttpClient,
              authenticationService: AuthenticationService,
              protected loaderService: LoaderService) {
    super(ApiConstants.CART_API, logger, http, authenticationService, loaderService);
  }

  public addToCartByBuyerCartId(buyerCartId: string) {
    return this.get('addToCartByBuyerCartId?buyerCartId=' + buyerCartId);
  }

  public getPassThroughItemsList(){
    return this.get('getPassThroughItemList');
  }

}
