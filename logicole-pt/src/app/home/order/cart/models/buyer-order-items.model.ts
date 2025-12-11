import {OrderItem} from '../../view-orders/models/order-item.model';

export class BuyerOrderItems {
  public exceptions: Array<string>;
  public items: Array<OrderItem> = [];
  public buyerName: string;
  public buyerId: string;

  // PT Use
  public collapsed: boolean;

  constructor(obj?: BuyerOrderItems) {
    this.exceptions = obj && obj.exceptions || [];
    this.items = obj && obj.items || [];
    this.buyerName = obj && obj.buyerName || '';
    this.buyerId = obj && obj.buyerId || '';
  }
}
