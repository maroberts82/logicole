import {InventorySystemRef} from '../../inventory/models/inv-system-ref.model';
import {SellerRef} from './seller-ref.model';

export class PickRequest {
  public id: string;
  public buyerRef: any;
  public createdBy: string;
  public createdDate: Date;
  public dueoutId: string;
  public enterpriseProductIdentifier: string;
  public fulfillmentRef: any;
  public inventorySystemRef: InventorySystemRef;
  public inventoryRecordId: string;
  public itemDescription: string;
  public packageUnitDescription: string;
  public queuedForPickQty: number;
  public sellerRef: SellerRef;
  public unitPrice: number;

  public selected: boolean;

  constructor(obj?: PickRequest) {
    this.id = obj && obj.id || '';
    this.buyerRef = obj && obj.buyerRef || null;
    this.dueoutId = obj && obj.dueoutId || '';
    this.enterpriseProductIdentifier = obj && obj.enterpriseProductIdentifier || '';
    this.fulfillmentRef = obj && obj.fulfillmentRef || null;
    this.inventorySystemRef = obj && obj.inventorySystemRef || null;
    this.itemDescription = obj && obj.itemDescription || '';
    this.packageUnitDescription = obj && obj.packageUnitDescription || '';
    this.inventoryRecordId = obj && obj.inventoryRecordId || '';
    this.queuedForPickQty = obj && obj.queuedForPickQty || null;
    this.sellerRef = obj && obj.sellerRef || null;
    this.unitPrice = obj && obj.unitPrice || null;
    this.createdBy = obj && obj.createdBy || '';
    this.createdDate = obj && obj.createdDate || null;
  }
}
