import {InvLocationTypeRef} from './inv-location-type-ref.model';
import {InventorySystemRef} from './inv-system-ref.model';

export class InventoryStorageLocationRef {
  public id: string;
  public parentId: string;
  public name: string;
  public hierarchy: string;
  public locationTypeRef: InvLocationTypeRef;
  public allowItemStorage: boolean;
 // public managingInventorySystemRefs: InventorySystemRef[];
  public systemRef: InventorySystemRef;
  public isPrimaryLocation: boolean;  // PT only

  public InventoryStorageLocationRef() {
    this.locationTypeRef = new InvLocationTypeRef();
   // this.managingInventorySystemRefs = [];
  }
}
