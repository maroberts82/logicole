import { SellerRef } from './seller-ref.model';
import { BuyerRef } from 'app/home/order/models/buyer-ref.model';
import { CurrentUserBtRef } from 'app/common-components/lc-workflow/models/current-user-bt-ref.model';

export class UserSellerAccount {
  public id: string;
  public accountNumber: string;
  public sellerRef: SellerRef;
  public buyerRef: BuyerRef;
  public userRef: CurrentUserBtRef;

  constructor(obj?: any);
  constructor(obj: UserSellerAccount) {
    this.id = obj && obj.id || '';
    this.accountNumber = obj && obj.accountNumber || null;
    this.sellerRef = obj && obj.sellerRef || new SellerRef();
    this.buyerRef = obj && obj.buyerRef || new BuyerRef();
    this.userRef = obj && obj.userRef || new CurrentUserBtRef();
  }

}
