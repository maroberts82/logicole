import {BuyerRef} from '../../order/models/buyer-ref.model';
import {SellerRef} from './seller-ref.model';

export class SellerCallNumber {
  public id: string;
  public buyerRef: BuyerRef;
  public sellerRef: SellerRef;
  public nextCallNumber: string;

  constructor(obj?: SellerCallNumber) {
    this.id = obj && obj.id;
    this.buyerRef = obj && obj.buyerRef;
    this.sellerRef = obj && obj.sellerRef;
    this.nextCallNumber = obj && obj.nextCallNumber;
  }
}
