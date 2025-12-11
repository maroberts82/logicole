import {FulfillmentHistory} from './fulfillment-history.model';
import {InvPackageUnit} from '../../inventory/models/inv-package-unit.model';
import { Offer } from 'app/home/order/catalog/catalog-search/models/offer.model';

export class FulfillmentActivity {
  public id: string;
  public buyerRef: any;
  public enterpriseProductIdentifier: string;
  public histories: Array<FulfillmentHistory>;
  public documentNumber: string;
  public offer: Offer;
  public orderLineItemId: string;
  public orderRef: any;
  public packageUnit: InvPackageUnit;
  public productDescription: string;
  public quantity: number;
  public sellerRef: any;
  public unitPrice: number;
  public collapsedHistoryFlag: boolean;
  public lastUpdatedDate: string;

  constructor(obj?: FulfillmentActivity) {
    this.id = obj && obj.id || '';
    this.buyerRef = obj && obj.buyerRef || null;
    this.enterpriseProductIdentifier = obj && obj.enterpriseProductIdentifier || '';
    this.histories = obj && obj.histories || [];
    this.documentNumber = obj && obj.documentNumber || '';
    this.orderLineItemId = obj && obj.orderLineItemId || '';
    this.orderRef = obj && obj.orderRef || null;
    this.packageUnit = obj && obj.packageUnit || new InvPackageUnit('', 0, '');
    this.productDescription = obj && obj.productDescription || '';
    this.quantity = obj && obj.quantity || null;
    this.sellerRef = obj && obj.sellerRef || null;
    this.unitPrice = obj && obj.unitPrice || null;
    this.lastUpdatedDate = obj && obj.lastUpdatedDate || '';
  }
}

