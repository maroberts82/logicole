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
export class PickRequestApiService extends ApiService {

  constructor(logger: LoggerService,
              http: HttpClient,
              authenticationService: AuthenticationService,
              protected loaderService: LoaderService) {
    super(ApiConstants.FULFILLMENT_API, logger, http, authenticationService, loaderService);
  }

  public generatePicklist(pickRequests) {
    return this.post('generatePicklist', pickRequests);
  }

  public cancelPickRequest(pickRequests) {
    return this.post('cancelPickRequest', pickRequests);
  }

  public getPickRequests(inventorySystemId: string) {
    return this.get('getPickRequestsByInventorySystemId?inventorySystemId=' + inventorySystemId);
  }

}
