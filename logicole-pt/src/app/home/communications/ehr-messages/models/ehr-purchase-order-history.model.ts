import {EhrPurchaseOrder} from './ehr-purchase-order.model';
import {PurchaseOrderResponse} from './purchase-order-response.model';
import {EhrRequestResponse} from './ehr-request-response.model';
import {DmlssEhrPurchaseOrder} from './dmlss-ehr-purchase-order.model';

export class EhrPurchaseOrderHistory {
  public id: string = '';
  public actionDate: Date;
  public siteOrgId: string = '';
  public customerOrgId: string = '';

  public purchaseOrder: EhrPurchaseOrder;
  public response: PurchaseOrderResponse;
  public requestInfo: EhrRequestResponse;
  public dmlssOrder: DmlssEhrPurchaseOrder;

  public receivedFromGenesisDate: Date;
  public sentToDmlssDate: Date;
  public lastSendAttemptDate: Date;

  public sendingPkiDn: string = '';
  public lastResponseCode: number = 0;
  public lastResponsePhrase: string = '';

  // PT Display fields
  public actionDateFormatted: string = '';
  public orderDateFormatted: string = '';
  public orderLineCount: number = 0;
}
