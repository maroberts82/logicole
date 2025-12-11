import {Injectable} from '@angular/core';
import {LoggerService} from '@lc-logger-service';
import {OrderFulfillmentApiService} from './order-fulfillment-api.service';
import {FulfillmentRecord} from '../../models/fulfillment-record.model';
import {NotificationService} from '@lc-services/*';
import {Observable} from 'rxjs';

@Injectable({
  providedIn: 'root'
})
export class OrderFulfillmentService {

  constructor(private logger: LoggerService,
              private notificationService: NotificationService,
              private orderFulfillmentApi: OrderFulfillmentApiService) {
  }

  public getManualFulfillmentList(selectedOwnerId) {
    return this.orderFulfillmentApi.getManualFulfillmentList(selectedOwnerId).toPromise().then(result => {
      return result;
    }, error => {
      this.notificationService.errorMsg('There was a problem retrieving the Fulfillment List',
        'Error Message', {positionClass: 'toast-top-center'});
      return;
    });
  }

  public processManualFulfillment(fulfillmentRecord: FulfillmentRecord) {
    return this.orderFulfillmentApi.processManualFulfillment(fulfillmentRecord);
  }

  public processAllManualFulfillment(fulfillmentRecords: FulfillmentRecord[]) {
    return this.orderFulfillmentApi.processAllManualFulfillment(fulfillmentRecords);
  }

  public processAllManualFulfillmentRejections(fulfillmentRecords: FulfillmentRecord[]) {
    return this.orderFulfillmentApi.processAllManualFulfillmentRejections(fulfillmentRecords);
  }

  public rejectFulfillment(fulfillmentRecord: FulfillmentRecord) {
    return this.orderFulfillmentApi.rejectFulfillment(fulfillmentRecord);
  }

  public processBackOrderRelease(): Observable<boolean> {
    return this.orderFulfillmentApi.processBackOrderRelease();
  }
}
