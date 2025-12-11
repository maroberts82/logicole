import {DmlssEhrPurchaseOrderStatus} from './dmlss-ehr-purchase-order-status.model';
import {EhrRequestResponse} from './ehr-request-response.model';
import {PurchaseOrderStatus} from './purchase-order-status.model';

export class EhrPurchaseOrderStatusHistory {
  public id: string = '';
  public actionDate: Date;
  public siteOrgId: string = '';
  public customerOrgId: string = '';

  public dmlssOrderStatus: DmlssEhrPurchaseOrderStatus;
  public requestInfo: EhrRequestResponse;
  public ehrOrderStatus: PurchaseOrderStatus;

  public genesisResponse: string = '';

  public receivedFromDmlssDate: Date;
  public sentToGenesisDate: Date;
  public lastSendAttemptDate: Date;

  public recipientPkiDn: string = '';
  public lastResponseCode: string = '';
  public lastResponsePhrase: string = '';

  // PT Display fields
  public actionDateFormatted: string = '';
  public orderDateFormatted: string = '';
  public statusLineCount: number = 0;
}
