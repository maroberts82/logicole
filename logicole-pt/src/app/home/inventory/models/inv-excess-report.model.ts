import {InventoryStorageLocationRef} from './inventory-storage-location-ref.model';

export class InvExcessReport {
  public id: string;
  public itemLocationId: string;
  public itemStorageId: string;
  public inventoryLocationRef: InventoryStorageLocationRef;
  public reportedQty: number;
  public availableQty: number;
  public cancelQty: number;
  public unitOfSale: string;
  public unitOfSalePrice: number;
  public lotNumber: string;
  public expirationDate: Date;
  public revisedExpirationDate: Date;
  public manufactureDate: Date;

  constructor(obj?: InvExcessReport) {
    this.id = obj && obj.id || '';
    this.itemLocationId = obj && obj.itemLocationId || '';
    this.itemStorageId = obj && obj.itemStorageId || '';
    this.inventoryLocationRef = obj && obj.inventoryLocationRef || null;
    this.reportedQty = obj && obj.reportedQty || 0;
    this.availableQty = obj && obj.availableQty || 0;
    this.cancelQty = obj && obj.cancelQty || 0;
    this.unitOfSale = obj && obj.unitOfSale || '';
    this.unitOfSalePrice = obj && obj.unitOfSalePrice || 0;
    this.lotNumber = obj && obj.lotNumber || '';
    this.expirationDate = obj && obj.expirationDate || new Date();
    this.revisedExpirationDate = obj && obj.revisedExpirationDate || new Date();
    this.manufactureDate = obj && obj.manufactureDate || new Date();
  }
}
