import {InvPotentialExcessItemStorage} from './inv-potential-excess-item-storage.model';
import {InventoryStorageLocationRef} from './inventory-storage-location-ref.model';

export class InvPotentialExcessItemLocation {
  public itemLocationId: string;
  public locationRef: InventoryStorageLocationRef;
  public itemStorage: InvPotentialExcessItemStorage[];

  constructor(obj?: InvPotentialExcessItemLocation) {
    this.itemLocationId = obj && obj.itemLocationId || '';
    this.locationRef = obj && obj.locationRef || null;
    if (obj && obj.itemStorage) {
      this.itemStorage = [];
      for (let i = 0; i < obj.itemStorage.length; i++) {
        this.itemStorage.push(new InvPotentialExcessItemStorage(obj.itemStorage[i]));
      }
    } else {
      this.itemStorage = [];
    }
  }
}
