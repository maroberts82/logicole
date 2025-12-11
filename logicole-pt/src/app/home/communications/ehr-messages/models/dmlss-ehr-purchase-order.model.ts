import {DmlssEhrPurchaseOrderLine} from './dmlss-ehr-purchase-order-line.model';

export class DmlssEhrPurchaseOrder {
  public CustomerAccountId: string = '';
  public Dodaac: string = '';
  public PurchaseOrderNumber: string = '';
  public OrderDate: Date;
  public OrderLines: Array<DmlssEhrPurchaseOrderLine>;
}
