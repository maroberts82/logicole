import {NgModule} from '@angular/core';
import {RootModule, UIRouterModule} from '@uirouter/angular';
import {LotManagementStates} from './lot-management-states';

const lotManagementRoutes: RootModule = {
  states: [
    LotManagementStates.SLEP_LOT_MANAGEMENT,
    LotManagementStates.SLEP_ADD_LOT,
    LotManagementStates.SLEP_APPROVE_DISAPPROVE_LOT,
    LotManagementStates.SLEP_EDIT_LOT,
    LotManagementStates.SLEP_VIEW_LOT,
    LotManagementStates.SLEP_BULK_UPDATE_LOT
  ]
};

@NgModule({
  imports: [UIRouterModule.forChild(lotManagementRoutes)],
  exports: [UIRouterModule]
})
export class LotManagementRouterModule {

}
