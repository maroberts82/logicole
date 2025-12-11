import {CartItem} from './cart-item.model';

export class CartList {
  public id: string;
  public name: string;
  public buyerRef: string;
  public userRef: string;
  public items: Array<CartItem> = [];
}
