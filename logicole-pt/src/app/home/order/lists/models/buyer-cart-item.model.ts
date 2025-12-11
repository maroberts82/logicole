export class BuyerCartItem {
  public id: string;
  public addedDate: string;
  public addedBy: string;
  public buyerRef: any;
  public cartPrice: number;
  public delayedDeliveryDate: Date;
  public delieryType: string;
  public isInCart: boolean;
  public isPassThroughItem: boolean;
  public isReplenishmentItem: boolean;
  public offer: any;
  public quantity: number;
  public quantityRequested: number;
  public specialHandling: string;

  constructor(obj?: BuyerCartItem) {
    this.id = obj && obj.id || '';
    this.addedDate = obj && obj.addedDate || '';
    this.addedBy = obj && obj.addedBy || '';
    this.buyerRef = obj && obj.buyerRef || null;
    this.cartPrice = obj && obj.cartPrice || 0;
    this.delayedDeliveryDate = obj && obj.delayedDeliveryDate || null;
    this.delieryType = obj && obj.delieryType || '';
    this.isInCart = obj && obj.isInCart || false;
    this.isPassThroughItem = obj && obj.isPassThroughItem || false;
    this.isReplenishmentItem = obj && obj.isReplenishmentItem || false;
    this.offer = obj && obj.offer || null;
    this.quantity = obj && obj.quantity || 0;
    this.quantityRequested = obj && obj.quantityRequested || null;
    this.specialHandling = obj && obj.specialHandling || '';
  }
}
