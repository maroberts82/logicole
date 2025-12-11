import { NgModule } from '@angular/core';
import {RequirementStates} from './requirements-states';
import {RouteConstants} from '@lc-constants/*';
import { UIRouterModule, RootModule } from '@uirouter/angular';


const requirementsRoutes: RootModule = {
  states: RequirementStates,
  useHash: false,
  otherwise: RouteConstants.LOGIN.url
};

@NgModule({
  imports: [UIRouterModule.forChild(requirementsRoutes)],
  exports: [UIRouterModule],
})
export class RequirementsRoutingModule { }
