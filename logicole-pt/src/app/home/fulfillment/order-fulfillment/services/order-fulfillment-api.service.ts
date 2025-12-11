import {Injectable} from '@angular/core';
import {ApiService} from '../../../../services/api.service';
import {LoggerService} from '@lc-logger-service';
import {ApiConstants} from '@lc-constants/*';
import {HttpClient} from '@angular/common/http';
import {LoaderService} from '../../../../services/loader.service';
import {AuthenticationService} from '@lc-services/*';
import {FulfillmentRecord} from '../../models/fulfillment-record.model';
import {Observable} from 'rxjs';

@Injectable({
  providedIn: 'root'
})
export class OrderFulfillmentApiService extends ApiService {

  constructor(logger: LoggerService,
              http: HttpClient,
              authenticationService: AuthenticationService,
              loaderService: LoaderService) {
    super(ApiConstants.FULFILLMENT_API, logger, http, authenticationService, loaderService);
  }

  public getManualFulfillmentList(selectedOwnerId: string) {
    return this.get('getManualFulfillmentList?inventoryOwnerId=' + selectedOwnerId);
  }

  public processManualFulfillment(fulfillmentRecord) {
    return this.post('processManualFulfillment', fulfillmentRecord);
  }

  public processAllManualFulfillment(fulfillmentRecords: FulfillmentRecord[]) {
    return this.post('processAllManualFulfillment', fulfillmentRecords);
  }

  public processAllManualFulfillmentRejections(fulfillmentRecords: FulfillmentRecord[]) {
    return this.post('rejectSelectedFulfillment', fulfillmentRecords);
  }

  public rejectFulfillment(fulfillmentRecord) {
    return this.post('rejectFulfillment', fulfillmentRecord);
  }

  public processBackOrderRelease(): Observable<boolean> {
    return this.get('processBackOrderRelease');
  }
}
