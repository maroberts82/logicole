import {EhrPurchaseOrderLine} from './ehr-purchase-order-line.model';

export class EhrPurchaseOrder {
  public dodaac: string = '';
  public customerAccountId: string = '';
  public purchaseOrderNumber: string = '';
  public orderDate: Date;
  public orderLines: Array<EhrPurchaseOrderLine>;
}
