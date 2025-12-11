import {RootModule, UIRouterModule} from '@uirouter/angular';
import {RouteConstants} from '@lc-constants/*';
import {NgModule} from '@angular/core';
import {ConsultantStates} from './consultant-states';

const consultantRoutes: RootModule = {
  states: ConsultantStates,
  useHash: false,
  otherwise: RouteConstants.LOGIN.url
};

@NgModule({
  imports: [UIRouterModule.forChild(consultantRoutes)],
  exports: [UIRouterModule],
})
export class ConsultantRoutingModule {
}
