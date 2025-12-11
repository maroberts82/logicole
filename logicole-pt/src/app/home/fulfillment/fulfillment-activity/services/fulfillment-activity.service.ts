import { Injectable } from '@angular/core';
import {LoggerService} from '@lc-logger-service';
import {FulfillmentActivityApiService} from './fulfillment-activity-api.service';
import {NotificationService} from '@lc-services/*';

@Injectable({
  providedIn: 'root'
})
export class FulfillmentActivityService {

  constructor(private logger: LoggerService,
              private notificationService: NotificationService,
              private fulfillmentActivityApi: FulfillmentActivityApiService) { }

  public getFulfillmentActivity(inventoryOwnerId){
    return this.fulfillmentActivityApi.getFulfillmentActivity(inventoryOwnerId).toPromise().then(result => {
      return result;
    }, error => {
      this.notificationService.errorMsg('There was a problem retrieving the Fulfillment List',
        'Error Message', {positionClass: 'toast-top-center'});
      return;
    });
  }
}
