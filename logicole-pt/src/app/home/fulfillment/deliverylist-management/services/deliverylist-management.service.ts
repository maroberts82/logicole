import { Injectable } from '@angular/core';
import {LoggerService} from '@lc-logger-service';
import {NotificationService, StateNavigationService} from '@lc-services/*';
import {DeliverylistManagementApiService} from './deliverylist-management-api.service';
import {DeliveryList} from '../../models/delivery-list.model';
import {BehaviorSubject, Observable} from 'rxjs';

@Injectable({
  providedIn: 'root'
})
export class DeliverylistManagementService {

  public deliveryListId: string;
  public deliveryListIds: string[] = [];

  public refreshDeliveryList$: BehaviorSubject<boolean> = new BehaviorSubject<boolean>(false);
  public refreshPrintDeliveryList$: BehaviorSubject<boolean> = new BehaviorSubject<boolean>(false);

  constructor(private logger: LoggerService,
              private navigationService: StateNavigationService,
              private notificationService: NotificationService,
              private deliverylistManagementApi: DeliverylistManagementApiService) { }

  public getDeliverylistRecords(inventoryOwnerId){
    return this.deliverylistManagementApi.getDeliveryLists(inventoryOwnerId).toPromise().then(result => {
     return result;
//      return true;
    }, error => {
      this.notificationService.errorMsg('There was a problem retrieving the Delivery Lists',
        'Error Message', {positionClass: 'toast-top-center'});
//      return false;
    });
  }

  public getProcessedDeliverylistRecords(inventoryOwnerId){
    return this.deliverylistManagementApi.getProcessedDeliveryLists(inventoryOwnerId).toPromise().then(result => {
      return result;
    }, error => {
      this.notificationService.errorMsg('There was a problem retrieving the Delivery Lists',
        'Error Message', {positionClass: 'toast-top-center'});
      return;
    });
  }

  public processDeliveryList(deliverListRecord: DeliveryList){
    return this.deliverylistManagementApi.processDeliveryList(deliverListRecord).toPromise().then(result => {
      return result;
    }, error => {
      this.notificationService.errorMsg('There was a problem processing this delivery list', 'Error Message', {positionClass: 'toast-top-center'});
      return;
    });
  }

  public getDeliveryListById() {
    return this.deliverylistManagementApi.getDeliveryListById(this.deliveryListId);
  }

  public getDeliveryListDataById(deliveryListId: string): Observable<DeliveryList> {
    return this.deliverylistManagementApi.getDeliveryListById(deliveryListId);
  }
}
