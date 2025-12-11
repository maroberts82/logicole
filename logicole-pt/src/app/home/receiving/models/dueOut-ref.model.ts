import {SellerRef} from '../../fulfillment/models/seller-ref.model';
import {PriorityCodeRef} from "../../order/cart/models/priority-code-ref.model";
import {DueinRef} from "./dueIn-ref.model";

export class DueOutRef {
  public id: string;
  public documentNumber: string;
  public dueOutQuantity: number;
  public enterpriseProductIdentifier: string;
  public priorityCodeRef: PriorityCodeRef;
  public customerDueinRef: DueinRef;

  // PT Only
  public changeDueOutQuantity: number;

  constructor(obj?: DueOutRef) {
    this.id = obj && obj.id || '';
    this.documentNumber = obj && obj.documentNumber || '';
    this.dueOutQuantity = obj && obj.dueOutQuantity || 0;
    this.enterpriseProductIdentifier = obj && obj.enterpriseProductIdentifier || '';
    this.priorityCodeRef = obj && obj.priorityCodeRef || new PriorityCodeRef();
    this.customerDueinRef = obj && obj.customerDueinRef || new DueinRef();
    this.changeDueOutQuantity = obj && obj.changeDueOutQuantity || 0;
  }
}



