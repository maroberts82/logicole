import {PriorityCodeRef} from '../../order/cart/models/priority-code-ref.model';
import {DueinRef} from '../../receiving/models/dueIn-ref.model';

export class DueOut {
  public id: string;
  public backOrderQuantity: number;
  public buyerRef: any;
  public dueOutQuantity: number;
  public enterpriseProductIdentifier: string;
  public fulfillmentRef: any;
  public packageUnitDescription: string;
  public productDescription: string;
  public queuedForDeliveryQuantity: number;
  public queuedForPickQuantity: number;
  public sellerRef: any;
  public unitPrice: number;
  public updatedBy: string;
  public updatedDate: Date;
  public userIssueQuantity: number;
  public priorityCodeRef: PriorityCodeRef;
  public documentNumber?: string;
  public customerDueinRef?: DueinRef;

  // PT ONLY
  public selected: boolean;
  public customerDescription: string;



  constructor(obj?: DueOut) {
    this.id = obj && obj.id || '';
    this.backOrderQuantity = 0;
    this.buyerRef = obj && obj.buyerRef || null;
    this.dueOutQuantity = obj && obj.dueOutQuantity || null;
    this.enterpriseProductIdentifier = obj && obj.enterpriseProductIdentifier || '';
    this.fulfillmentRef = obj && obj.fulfillmentRef || null;
    this.packageUnitDescription = obj && obj.packageUnitDescription || '';
    this.productDescription = obj && obj.productDescription || '';
    this.queuedForDeliveryQuantity = obj && obj.queuedForDeliveryQuantity || null;
    this.queuedForPickQuantity = obj && obj.queuedForPickQuantity || null;
    this.sellerRef = obj && obj.sellerRef || null;
    this.unitPrice = obj && obj.unitPrice || null;
    this.updatedBy = obj && obj.updatedBy || '';
    this.updatedDate = obj && obj.updatedDate || null;
    this.userIssueQuantity = obj && obj.userIssueQuantity || null;
    this.priorityCodeRef = obj && obj.priorityCodeRef || null;
    this.documentNumber = obj?.documentNumber || null;
    this.selected = obj && obj.selected || false;
    this.customerDueinRef = obj?.customerDueinRef ?? null;
    this.customerDescription = obj?.customerDescription ?? null;

  }
}
