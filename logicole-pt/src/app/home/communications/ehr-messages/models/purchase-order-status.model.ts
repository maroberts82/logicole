import {PurchaseOrderStatusLine} from './purchase-order-status-line.model';

export class PurchaseOrderStatus {
  public dodaac: string = '';
  public messageIdentifier: string = '';
  public purchaseOrderNumber: string = '';
  public purchaseOrderStatusType: string = '';
  public customerAccountId: string = '';
  public orderDate: Date;
  public orderLineStatuses: Array<PurchaseOrderStatusLine>;
}
