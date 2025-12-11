import {Injectable} from '@angular/core';
import {LoggerService} from '@lc-logger-service';
import {PutAwayApiService} from './putaway-api.service';
import {NotificationService} from '@lc-services/*';



@Injectable({
  providedIn: 'root'
})
export class PutAwayService {

  constructor(private logger: LoggerService,
              private putawayApiService: PutAwayApiService,
              private notificationService: NotificationService) {

  }

  public getPutAwayRequestbyInventoryOwner(inventoryOwnerId) {
    return this.putawayApiService.getPutAwayRequestbyInventoryOwner(inventoryOwnerId).toPromise().then(result => {
      return result;
    }, error => {
      this.notificationService.errorMsg('There was a problem retreiving the list', 'Error Message', {positionClass: 'toast-top-center'});
      return;
    });
  }
}
