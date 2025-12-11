import {WishlistItem} from './wishlist-item.model';

export class Wishlist {
  public id: string;
  public name: string;
  public buyerIdentifier: string;
  public userIdentifier: string;
  public customerItemSourcings: Array<WishlistItem> = [];

  constructor(obj?: Wishlist) {
    this.id = obj && obj.id || null;
    this.name = obj && obj.name || '';
    this.buyerIdentifier = obj && obj.buyerIdentifier || null;
    this.userIdentifier = obj && obj.userIdentifier || null;
    this.customerItemSourcings = obj && obj.customerItemSourcings || [];
  }
}

