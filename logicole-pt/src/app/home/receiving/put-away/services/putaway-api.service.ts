import {Injectable} from '@angular/core';
import {LoggerService} from '@lc-logger-service';
import {HttpClient} from '@angular/common/http';
import {ApiConstants} from '@lc-constants/*';
import {ApiService} from '../../../../services/api.service';
import {LoaderService} from '../../../../services/loader.service';
import {AuthenticationService} from '@lc-services/*';

@Injectable({
  providedIn: 'root'
})
export class PutAwayApiService extends ApiService {

  constructor(logger: LoggerService,
              http: HttpClient,
              authenticationService: AuthenticationService,
              protected loaderService: LoaderService) {
    super(ApiConstants.INVENTORY_API, logger, http, authenticationService, loaderService);
  }

  public getPutAwayRequestbyInventoryOwner(inventoryOwnerId){
    return this.get('getPutAwayRequestbyInventoryOwner?inventoryOwnerId=' + inventoryOwnerId);
  }
}
