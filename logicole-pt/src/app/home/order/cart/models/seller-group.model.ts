import {CartItem} from './cart-item.model';
import {SellerTypeOrderConfiguration} from '../../../fulfillment/models/seller-type-order-configuration.model';
import { CurrentUserBtRef } from 'app/common-components/lc-workflow/models/current-user-bt-ref.model';

export class SellerGroup {
  public exceptions: Array<string>;
  public funds: any;  // TODO import fund object
  public items: Array<CartItem> = [];
  public sellerName: string;
  public sellerId: string;
  public sellerTypeOrderConfiguration: SellerTypeOrderConfiguration;
  public isNonReimbursable: boolean;

  // PT Use
  public collapsed: boolean;
  public totalPrice: number;
  public isNonSubmitOrder: boolean;
  public assignedSellerGroupCartUser: CurrentUserBtRef;

  constructor(obj?: SellerGroup) {
    this.exceptions = obj && obj.exceptions || [];
    this.funds = obj && obj.funds || null;
    this.items = obj && obj.items || [];
    this.sellerName = obj && obj.sellerName || '';
    this.sellerId = obj && obj.sellerId || '';
    this.sellerTypeOrderConfiguration = obj && obj.sellerTypeOrderConfiguration || new SellerTypeOrderConfiguration();
    this.isNonReimbursable = obj && obj.isNonReimbursable || null;
  }
}
