import { NgModule } from '@angular/core';
import {ReferenceDataStates} from './reference-data-states';
import {RouteConstants} from '@lc-constants/*';
import { RootModule, UIRouterModule } from '@uirouter/angular';


const referenceDataRoutes: RootModule = {
  states: ReferenceDataStates,
  useHash: false,
  otherwise: RouteConstants.LOGIN.url
};

@NgModule({
  imports: [UIRouterModule.forChild(referenceDataRoutes)],
  exports: [UIRouterModule],
})
export class ReferenceDataRoutingModule { }
