import { NgModule } from '@angular/core';
import {SectionStates} from './section-states';
import {RouteConstants} from '@lc-constants/*';
import { UIRouterModule, RootModule } from '@uirouter/angular';


const sectionRoutes: RootModule = {
  states: SectionStates,
  useHash: false,
  otherwise: RouteConstants.LOGIN.url
};

@NgModule({
  imports: [UIRouterModule.forChild(sectionRoutes)],
  exports: [UIRouterModule],
})

export class SectionRoutingModule { }
