import { NgModule } from '@angular/core';
import { RootModule, UIRouterModule } from '@uirouter/angular';
import {ProjectStates} from './project-states';
import {RouteConstants} from '@lc-constants/*';


const projectRoutes: RootModule = {
  states: ProjectStates,
  useHash: false,
  otherwise: RouteConstants.LOGIN.url
};

@NgModule({
  imports: [UIRouterModule.forChild(projectRoutes)],
  exports: [UIRouterModule],
})
export class ProjectRoutingModule { }
