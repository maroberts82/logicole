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
export class PicklistManagementApiService extends ApiService {

  constructor(logger: LoggerService,
              http: HttpClient,
              authenticationService: AuthenticationService,
              protected loaderService: LoaderService) {
    super(ApiConstants.FULFILLMENT_API, logger, http, authenticationService, loaderService);
  }

  public getPickLists(inventorySystemId: string) {
    return this.get(`getPickListsByInventorySystemId?inventorySystemId=${inventorySystemId}`);
  }

  public getConfirmedPicklistRecords(inventorySystemId: string) {
    return this.get(`getConfirmedPickListsByInventorySystemId?inventorySystemId=${inventorySystemId}`);
  }

  public confirmPickList(picklist) {
    return this.post('confirmPicklist', picklist);
  }

  public getPickListById(pickListId: string) {
    return this.get(`getPickListById?pickListId=${pickListId}`);
  }

  public getPickListReportDataById(pickListId: string) {
    return this.get(`getPickListReportDataById?pickListId=${pickListId}`);
  }


}
