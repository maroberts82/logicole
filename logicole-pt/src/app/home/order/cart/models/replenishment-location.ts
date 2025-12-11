import {InventoryStorageLocationRef} from '../../../inventory/models/inventory-storage-location-ref.model';

export class ReplenishmentLocation {
  public itemLocationIdentifier: string;
  public locationRef: InventoryStorageLocationRef;
  public replenishmentQty: number;

  constructor(obj?: ReplenishmentLocation) {
    this.itemLocationIdentifier = obj && obj.itemLocationIdentifier || '';
    this.replenishmentQty = obj && obj.replenishmentQty || 0;
  }
}
