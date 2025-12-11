import {RootModule, UIRouterModule} from '@uirouter/angular';
import { NgModule } from '@angular/core';
import {RouteConstants} from '@lc-constants/*';
import {SpaceStates} from './space-states';


const spaceRoutes: RootModule = {
  states: SpaceStates,
  useHash: false,
  otherwise: RouteConstants.LOGIN.url
};

@NgModule({
  imports: [UIRouterModule.forChild(spaceRoutes)],
  exports: [UIRouterModule],
})
export class SpaceRoutingModule { }
