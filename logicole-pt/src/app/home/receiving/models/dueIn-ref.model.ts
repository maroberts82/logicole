import {BuyerRef} from '../../order/models/buyer-ref.model';

export class DueinRef {
  public id: string;
  public documentNumber: string;
  public orderItemLineId: string;
  public buyerRef: BuyerRef;
  public callNumber: string;

  constructor(obj?: DueinRef) {
    this.id = obj && obj.id || '';
    this.documentNumber = obj && obj.documentNumber || '';
    this.orderItemLineId = obj && obj.orderItemLineId || '';
    this.buyerRef = obj && obj.buyerRef || null;
    this.callNumber = obj && obj.callNumber || '';
  }

}



