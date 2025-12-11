import {Observable, of} from 'rxjs';
import {DeliveryList} from '../../models/delivery-list.model';

export class DeliverylistManagementServiceMock {

  public getDeliverylistRecords(inventoryOwnerId) {

    return false;
  }

  public getProcessedDeliverylistRecords(inventoryOwnerId) {
    return null;
  }

  public processDeliveryList(deliverListRecord: DeliveryList) {
    return null;
  }

  public getDeliveryListById() {
    return of();
  }

  public getDeliveryListDataById(deliveryListId: string): Observable<DeliveryList> {
    return of();
  }
}
