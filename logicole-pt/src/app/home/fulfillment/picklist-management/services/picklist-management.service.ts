import {Injectable} from '@angular/core';
import {LoggerService} from '@lc-logger-service';
import {NotificationService, StateNavigationService} from '@lc-services/*';
import {PicklistManagementApiService} from './picklist-management-api.service';
import {PickList} from '../../models/pick-list.model';
import {Observable} from 'rxjs';

@Injectable({
  providedIn: 'root'
})
export class PicklistManagementService {

  public filteredDataList: any[];

  public pickListId: string;
  public pickListIds: string[] = [];

  constructor(private logger: LoggerService,
              private navigationService: StateNavigationService,
              private notificationService: NotificationService,
              private picklistManagementApi: PicklistManagementApiService) {
  }


  public confirmPickList(pickList) {
    return this.picklistManagementApi.confirmPickList(pickList);
  }

  public getPicklistRecords(inventoryOwnerId) {
    return this.picklistManagementApi.getPickLists(inventoryOwnerId);
  }

  public getConfirmedPicklistRecords(inventorySystemId: string) {
    return this.picklistManagementApi.getConfirmedPicklistRecords(inventorySystemId);
  }

  public getStagedItemCount() {
    // return this.getPicklistRecords().length;
  }

  public setFilteredPicklistRecords(filteredData: any[]) {
    this.filteredDataList = filteredData;
  }

  public getPickListById(): Observable<PickList> {
    return this.picklistManagementApi.getPickListById(this.pickListId);
  }

  public getPickListReportDataById(pickListId: string): Observable<PickList> {
    return this.picklistManagementApi.getPickListReportDataById(pickListId);
  }

}
