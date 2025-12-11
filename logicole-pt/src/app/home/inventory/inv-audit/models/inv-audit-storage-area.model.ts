import {InventoryStorageLocationRef} from '../../models/inventory-storage-location-ref.model';

export class InvAuditStorageArea {
  public id: string = '';
  public name: string = '';
  public locations: InventoryStorageLocationRef[] = [];
}
