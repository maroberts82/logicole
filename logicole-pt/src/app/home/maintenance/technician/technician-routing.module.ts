import {RootModule, UIRouterModule} from '@uirouter/angular';
import {RouteConstants} from '@lc-constants/*';
import {NgModule} from '@angular/core';
import {TechnicianStates} from './technician-states';

const technicianRoutes: RootModule = {
  states: TechnicianStates,
  useHash: false,
  otherwise: RouteConstants.LOGIN.url
};

@NgModule({
  imports: [UIRouterModule.forChild(technicianRoutes)],
  exports: [UIRouterModule]
})
export class TechnicianRoutingModule {
}
