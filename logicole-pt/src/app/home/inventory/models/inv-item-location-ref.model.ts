import {InventoryStorageLocationRef} from './inventory-storage-location-ref.model';
export class InvItemLocationRef {
  public itemLocationIdentifier: string;
  public locationRef: InventoryStorageLocationRef;

  constructor(obj?: any);
  constructor(obj: InvItemLocationRef){
    this.itemLocationIdentifier = obj && obj.itemLocationIdentifier || '';
    this.locationRef = obj && obj.locationRef || new InventoryStorageLocationRef();
  }
}
