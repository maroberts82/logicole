import {Injectable} from '@angular/core';
import {ApiService} from '../../../../services/api.service';
import {LoggerService} from '@lc-logger-service';
import {ApiConstants} from '@lc-constants/*';
import {HttpClient} from '@angular/common/http';
import {LoaderService} from '../../../../services/loader.service';
import {AuthenticationService} from '@lc-services/*';


@Injectable({
  providedIn: 'root'
})
export class DeliverylistManagementApiService extends ApiService  {

  constructor(logger: LoggerService,
              http: HttpClient,
              authenticationService: AuthenticationService,
              protected loaderService: LoaderService) {
    super(ApiConstants.DELIVERY_API, logger, http, authenticationService, loaderService);
  }

  public getDeliveryLists(inventorySystemId: string) {
    return this.get('getGeneratedDeliveryListsByInventorySystemId?inventorySystemId=' + inventorySystemId);
  }

  public getProcessedDeliveryLists(inventorySystemId: string) {
    return this.get('getProcessedDeliveryListsByInventorySystemId?inventorySystemId=' + inventorySystemId);
  }

  public processDeliveryList(deliveryListRecord) {
    return this.post('processDeliveryList', deliveryListRecord);
  }

  public getDeliveryListById(deliveryListId: string) {
    return this.get(`getDeliveryListById?deliveryListId=${deliveryListId}`);
  }


}
