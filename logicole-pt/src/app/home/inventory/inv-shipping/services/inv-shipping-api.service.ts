import {Injectable} from '@angular/core';
import {HttpClient} from '@angular/common/http';
import {ApiConstants} from '@lc-constants/*';
import {ApiService} from '../../../../services/api.service';
import {AuthenticationService, LoggerService} from '@lc-services/*';
import {LoaderService} from '../../../../services/loader.service';

@Injectable(
  {providedIn: 'root'}
)
export class InvShippingApiService extends ApiService {

  constructor(logger: LoggerService,
              http: HttpClient,
              authenticationService: AuthenticationService,
              protected loaderService: LoaderService) {
    super(ApiConstants.TRANSPORTATION_API, logger, http, authenticationService, loaderService);
  }

  public getShipments() {
    return this.get('getShipments');
  }

  public getShipmentById(id: string) {
    return this.get('getShipmentById?shipmentId=' + id);
  }

  public getInShipments() {
    return this.get('getInShipments');
  }

  public getOutShipments() {
    return this.get('getOutShipments');
  }

  public getShippers() {
    return this.get('getShippers');
  }

  public getShipperById(id: string) {
    return this.get('getShipperById?shipperId=' + id);
  }

  public getShipperByName(name: string) {
    return this.get('getShipperByName?shipperName=' + name);
  }
}
