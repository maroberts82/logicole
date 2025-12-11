import { Injectable } from '@angular/core';
import {LoggerService} from '@lc-logger-service';
import {PickRequestApiService} from './pick-request-api.service';
import {NotificationService} from '@lc-services/*';

@Injectable({
  providedIn: 'root'
})
export class StagedItemsService {

  constructor(private logger: LoggerService, private pickRequestApi: PickRequestApiService, private notificationService: NotificationService) { }


  public generatePicklist(pickRequests){
    return this.pickRequestApi.generatePicklist(pickRequests);
  }

  public cancelPickRequest(pickRequests){
    return this.pickRequestApi.cancelPickRequest(pickRequests).toPromise().then(result => {
      return result;
    }, error => {
      this.notificationService.errorMsg('There was a problem canceling the Items',
        'Error Message', {positionClass: 'toast-top-center'});
      return;
    });
  }

  public getPickRequestRecords(sellerId){
    return this.pickRequestApi.getPickRequests(sellerId).toPromise().then(result => {
      return result;
    }, error => {
      this.notificationService.errorMsg('There was a problem retrieving the Staged Items',
        'Error Message', {positionClass: 'toast-top-center'});
      return;
    });
  }
}
