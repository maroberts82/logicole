import {RootModule, UIRouterModule} from '@uirouter/angular';
import {RouteConstants} from '@lc-constants/*';
import {ModalityStates} from './modality-states';
import {NgModule} from '@angular/core';

const modalityRoutes: RootModule = {
  states: ModalityStates,
  useHash: false,
  otherwise: RouteConstants.LOGIN.url
};

@NgModule({
  imports: [UIRouterModule.forChild(modalityRoutes)],
  exports: [UIRouterModule],
})
export class ModalityRoutingModule {
}
