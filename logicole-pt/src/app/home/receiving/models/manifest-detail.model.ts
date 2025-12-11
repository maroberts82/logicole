
import {InvStratification} from '../../inventory/models/inv-stratification.model';
import {InventoryStorageLocationRef} from '../../inventory/models/inventory-storage-location-ref.model';
export class ManifestDetail {

  public expirationDate: Date;
  public lotNumber: string;
  public inventoryLocationRef: InventoryStorageLocationRef;
  public manufacturerDate: Date;
  public quantity: number;
  public stratification: InvStratification;

  constructor(obj?: ManifestDetail) {
    this.expirationDate = obj && obj.expirationDate || null;
    this.lotNumber = obj && obj.lotNumber || null;
    this.inventoryLocationRef = obj && obj.inventoryLocationRef || null;
    this.manufacturerDate = obj && obj.manufacturerDate || null;
    this.quantity = 0;
    this.stratification = obj && obj.stratification || null;
  }

}
