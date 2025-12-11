import {RootModule, UIRouterModule} from '@uirouter/angular';
import {RouteConstants} from '@lc-constants/*';
import {NgModule} from '@angular/core';
import {ReferenceDataStates} from './reference-data-states';

const referenceDataModule: RootModule = {
  states: ReferenceDataStates,
  useHash: false,
  otherwise: RouteConstants.LOGIN.url
};

@NgModule({
  imports: [UIRouterModule.forChild(referenceDataModule)],
  exports: [UIRouterModule]
})
export class ReferenceDataRoutingModule {
}
