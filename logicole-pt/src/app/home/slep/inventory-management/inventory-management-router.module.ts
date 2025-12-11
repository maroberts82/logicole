import {NgModule} from '@angular/core';
import {RootModule, UIRouterModule} from '@uirouter/angular';
import {InventoryManagementStates} from './inventory-management-states';

const inventoryManagementRoutes: RootModule = {
  states: [
    InventoryManagementStates.SLEP_INVENTORY_MANAGEMENT,
    InventoryManagementStates.SLEP_EDIT_INVENTORY,
    InventoryManagementStates.SLEP_INVENTORY_ADD_LOTS
  ]
};

@NgModule({
  imports: [UIRouterModule.forChild(inventoryManagementRoutes)],
  exports: [UIRouterModule]
})
export class InventoryManagementRouterModule {

}
