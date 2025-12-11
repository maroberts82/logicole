import { CartItem } from './cart-item.model';

export class PurchaseRequest {
  public id: string;
  public buyerRef: string;
  public ciic: string;
  public delayedDeliveryDate: Date;
  public electronicSubmit: boolean;
  public funds: any;  // TODO import fund object
  public items: Array<CartItem> = [];
  public pricingAgreement: any;   // TODO create object
  // public primeVendorCreditOrder: boolean;
  // public primeVendorDelayedDelivery: "";
  // public primeVendorEmergencyOrder: boolean;
  // public primeVendorHoldingOrder: boolean;
  public shippingAddress: any;  // TODO import address object
  public specialHandeling: string;
  public totalCost: number;
}
