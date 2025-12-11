import {ControlledInventoryItemCode} from '../../catalog/models/controlled-inventory-item-code.model';
import {InventoryStorageLocationRef} from '../../inventory/models/inventory-storage-location-ref.model';

export class PickDetails {
  public discrepancyQty: number;
  public dueoutId: string;
  public enterpriseProductIdentifier: string;
  public fulfillmentRefId: string;
  public inventoryRecordId: string;
  public inPickQty: number;
  public itemDescription: string;
  public itemId: string;
  public itemLocationId: string;
  public itemStorageId: string;
  public locationName: string;
  public pickDetailId: string;
  public quantityPicked: number;
  public lotNumber: string;
  public expirationDate: Date;
  public status: string;
  public discrepancy: boolean;
  public isHazardousItem: boolean;
  public controlledInventoryItemCodeRef: ControlledInventoryItemCode;
  public locationRef: InventoryStorageLocationRef;
  public buyerName: string;
  public isLocked: boolean;


  constructor(obj?: PickDetails) {
    this.discrepancyQty = obj && obj.discrepancyQty || null;
    this.dueoutId = obj && obj.dueoutId || '';
    this.enterpriseProductIdentifier = obj && obj.enterpriseProductIdentifier || '';
    this.fulfillmentRefId = obj && obj.fulfillmentRefId || '';
    this.inventoryRecordId = obj && obj.inventoryRecordId || '';
    this.inPickQty = obj && obj.inPickQty || null;
    this.itemDescription = obj && obj.itemDescription || '';
    this.itemId = obj && obj.itemId || '';
    this.itemLocationId = obj && obj.itemLocationId || '';
    this.itemStorageId = obj && obj.itemStorageId || '';
    this.locationName = obj && obj.locationName || '';
    this.pickDetailId = obj && obj.pickDetailId || '';
    this.quantityPicked = obj && obj.quantityPicked || null;
    this.lotNumber = obj && obj.lotNumber || '';
    this.expirationDate = obj && obj.expirationDate || null;
    this.status = obj && obj.status || '';
    this.discrepancy = obj && obj.discrepancy || false;
    this.isHazardousItem = obj && obj.isHazardousItem || false;
    this.controlledInventoryItemCodeRef = obj && obj.controlledInventoryItemCodeRef || null;
    this.locationRef = obj && obj.locationRef || null;
    this.buyerName = obj && obj.buyerName || '';
    this.isLocked = obj && obj.isLocked || false;
  }
}
