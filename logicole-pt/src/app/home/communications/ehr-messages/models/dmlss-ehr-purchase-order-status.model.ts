import {DmlssEhrPurchaseOrderStatusLine} from './dmlss-ehr-purchase-order-status-line.model';

export class DmlssEhrPurchaseOrderStatus {
  public Dodaac: string = '';
  public CustomerAccountId: string = '';
  public MessageIdentifier: string = '';
  public PurchaseOrderNumber: string = '';
  public PurchaseOrderStatusType: string = '';
  public OrderDate: Date;
  public OrderLineStatuses: Array<DmlssEhrPurchaseOrderStatusLine>;
}
