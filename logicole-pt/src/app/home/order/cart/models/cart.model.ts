import {SellerGroup} from './seller-group.model';

export class Cart {
  public id: string;
  public buyerRef: any;
  public sellerGroups: Array<SellerGroup>;

  constructor(obj?: Cart) {
    this.id = obj && obj.id || '';
    this.buyerRef = obj && obj.buyerRef || null;
    this.sellerGroups = obj && obj.sellerGroups || [];
    if (this.sellerGroups.length > 0) {
      for (const sellGroup of this.sellerGroups) {
        sellGroup.collapsed = true;
        sellGroup.totalPrice = 0;
        for (let i = 0; i < sellGroup.items.length; i++) {
          sellGroup.totalPrice = sellGroup.items[i].cartPrice * sellGroup.items[i].quantity + sellGroup.totalPrice;
        }
       sellGroup.assignedSellerGroupCartUser= null;
       sellGroup.assignedSellerGroupCartUser = sellGroup.items[0].assignedUserRef;
      }
    }
  }
}
