
import {CurrentUserBtRef} from '../../asset/classification-request/models/current-user-bt-ref.model';
export class FulfillmentHistory {
  public id: string;
  public createdDate: string;
  public price: number;
  public quantity: number;
  public reason: string;
  public userRef: CurrentUserBtRef;

  constructor(obj?: FulfillmentHistory) {
    this.id = obj && obj.id || '';
    this.createdDate = obj && obj.createdDate || '';
    this.price = obj && obj.price || null;
    this.quantity = obj && obj.quantity || null;
    this.reason = obj && obj.reason || '';
    this.userRef = obj && obj.userRef || null;
  }
}

