import {RootModule, UIRouterModule} from '@uirouter/angular';
import {RouteConstants} from '@lc-constants/*';
import {NgModule} from '@angular/core';
import {CustodianStates} from './custodian-states';

const custodianRoutes: RootModule = {
  states: CustodianStates,
  useHash: false,
  otherwise: RouteConstants.LOGIN.url
};

@NgModule({
  imports: [UIRouterModule.forChild(custodianRoutes)],
  exports: [UIRouterModule],
})
export class CustodianRoutingModule {
}
