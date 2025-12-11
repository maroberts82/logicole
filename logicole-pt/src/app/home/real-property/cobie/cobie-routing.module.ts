import {NgModule} from '@angular/core';
import {RootModule, UIRouterModule} from '@uirouter/angular';
import {RouteConstants} from '@lc-constants/*';
import {COBieStates} from './cobie-states';

const cobieRoutes: RootModule = {
  states: COBieStates,
  useHash: false,
  otherwise: RouteConstants.LOGIN.url
};

@NgModule({
  imports: [UIRouterModule.forChild(cobieRoutes)],
  exports: [UIRouterModule],
})
export class COBieRoutingModule {

}
