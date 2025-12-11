import {RouteConstants} from '@lc-constants/*';
import {Ng2StateDeclaration} from '@uirouter/angular';
import {InventoryManagementComponent} from './inventory-management.component';
import {EditInventoryComponent} from './edit-inventory/edit-inventory.component';
import {AddLotsToInventoryComponent} from './edit-inventory/add-lots-to-inventory/add-lots-to-inventory.component';

export class InventoryManagementStates {

  public static SLEP_INVENTORY_MANAGEMENT: Ng2StateDeclaration = {
    url: RouteConstants.SLEP_INVENTORY_MANAGEMENT.url,
    name: RouteConstants.SLEP_INVENTORY_MANAGEMENT.name,
    component: InventoryManagementComponent,
    data: {'route': RouteConstants.SLEP_INVENTORY_MANAGEMENT}
  };
  public static SLEP_EDIT_INVENTORY: Ng2StateDeclaration = {
    url: RouteConstants.SLEP_EDIT_INVENTORY.url,
    name: RouteConstants.SLEP_EDIT_INVENTORY.name,
    component: EditInventoryComponent,
    data: {'route': RouteConstants.SLEP_EDIT_INVENTORY}
  };
  public static SLEP_INVENTORY_ADD_LOTS: Ng2StateDeclaration = {
    url: RouteConstants.SLEP_INVENTORY_ADD_LOTS.url,
    name: RouteConstants.SLEP_INVENTORY_ADD_LOTS.name,
    component: AddLotsToInventoryComponent,
    data: {'route': RouteConstants.SLEP_INVENTORY_ADD_LOTS}
  };
}
