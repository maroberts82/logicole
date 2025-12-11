import {Observable, of} from 'rxjs';
import {PickList} from '../../models/pick-list.model';

export class PicklistManagementServiceMock {

  public confirmPickList(pickList) {
    return false;
  }

  public getPicklistRecords(inventoryOwnerId) {
    return of();
  }


  public getPickListById(): Observable<PickList> {
    return of();
  }

  public getPickListReportDataById(): Observable<PickList> {
    return of();
  }
}
