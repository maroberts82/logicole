import {ItemRef} from '../../models/item-ref.model';
import {SellerRef} from '../../../fulfillment/models/seller-ref.model';

export class EnterpriseSourceSummary {
  public id: string = '';
  public enterpriseProductIdentifier: string = '';
  public itemRef: ItemRef;
  public sellerRef: SellerRef;
  public packageUnit: string = '';
  public packageQuantity: number;
  public packageUnitDescription: string = '';
  public sellerProductIdentifier: string = '';
  public price: number;
  // PT only
  public selected: boolean = false;

  constructor(obj?: EnterpriseSourceSummary) {
    this.id = obj && obj.id;
    this.enterpriseProductIdentifier = obj && obj.enterpriseProductIdentifier;
    this.itemRef = obj && obj.itemRef || new ItemRef();
    this.sellerRef = obj && obj.sellerRef || new SellerRef();
    this.packageUnit = obj && obj.packageUnit || null;
    this.packageQuantity = obj && obj.packageQuantity || 0;
    this.packageUnitDescription = obj && obj.packageUnitDescription;
    this.sellerProductIdentifier = obj && obj.sellerProductIdentifier;
    this.price = obj && obj.price || 0;
    // PT only
    this.selected = obj && obj.selected || false;
  }
}
