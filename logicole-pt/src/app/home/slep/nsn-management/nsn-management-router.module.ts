import {NgModule} from '@angular/core';
import {RootModule, UIRouterModule} from '@uirouter/angular';
import {NsnManagementStates} from './nsn-management-states';

const nsnManagementRoutes: RootModule = {
  states: [
    NsnManagementStates.SLEP_NSN_MANAGEMENT,
    NsnManagementStates.SLEP_ADD_NSN,
    NsnManagementStates.SLEP_EDIT_NSN
  ]
};

@NgModule({
  imports: [UIRouterModule.forChild(nsnManagementRoutes)],
  exports: [UIRouterModule]
})
export class NsnManagementRouterModule {

}
