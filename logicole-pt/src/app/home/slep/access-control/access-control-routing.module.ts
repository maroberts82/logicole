import {NgModule} from '@angular/core';
import {RootModule, UIRouterModule} from '@uirouter/angular';
import {AccessControlStates} from './access-control-states';

//
const accessControlRoutes: RootModule = {
  states: [AccessControlStates.SLEP_ACCESS_CONTROL]
};

@NgModule({
  imports: [UIRouterModule.forChild(accessControlRoutes)],
  exports: [UIRouterModule]
})
export class AccessControlRoutingModule {

}
