import {RootModule, UIRouterModule} from '@uirouter/angular';
import {RouteConstants} from '@lc-constants/*';
import {HelpStates} from './help-states';
import {NgModule} from '@angular/core';

const HelpRoutes: RootModule = {
  states: HelpStates,
  useHash: true,
  otherwise: RouteConstants.LOGIN.url
};

@NgModule({
  imports: [UIRouterModule.forChild(HelpRoutes)],
  exports: [UIRouterModule],
})
export class HelpRoutingModule {
}
