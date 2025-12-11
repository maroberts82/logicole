import {InventorySystemRef} from './inv-system-ref.model';
import {CatalogRef} from '../../catalog/models/catalog-ref.model';
import {ItemRef} from '../../catalog/models/item-ref.model';
import {InventoryStorageLocationRef} from './inventory-storage-location-ref.model';

export class InvReplenishSearchRec {
  public id: string;
  public catalogRef: CatalogRef;
  public inventoryMethod: string;
  public inventorySystemRef: InventorySystemRef;
  public itemRef: ItemRef;
  public replenishmentQuantity: number = null;
  public locationRef: InventoryStorageLocationRef;
  public itemLocationIdentifier: string;
  public level: number;


  // PT only
  public replenishmentAmount: number;

  constructor(obj?: any);
  constructor(obj: InvReplenishSearchRec) {
    this.id = obj && obj.id || null;
    this.catalogRef = obj && obj.catalogRef || new CatalogRef();
    this.inventoryMethod = obj && obj.inventoryMethod || '';
    this.inventorySystemRef = obj && obj.inventorySystemRef || new InventorySystemRef();
    this.itemRef = obj && obj.itemRef || new ItemRef();
    this.replenishmentQuantity = obj && obj.replenishmentQuantity || null;
    this.replenishmentAmount = obj && obj.replenishmentAmount || null;
    this.locationRef = obj && obj.locationRef || new InventoryStorageLocationRef();
    this.itemLocationIdentifier = obj && obj.itemLocationIdentifier || '';
    this.level = obj && obj.level || 0;

  }

}
