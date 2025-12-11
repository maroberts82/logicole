import {RootModule, UIRouterModule} from '@uirouter/angular';
import {RouteConstants} from '@lc-constants/*';
import {NgModule} from '@angular/core';
import {MaintenanceTeamStates} from './maintenance-team-states';

const teamRoutes: RootModule = {
  states: MaintenanceTeamStates,
  useHash: false,
  otherwise: RouteConstants.LOGIN.url
};

@NgModule({
  imports: [UIRouterModule.forChild(teamRoutes)],
  exports: [UIRouterModule]
})
export class MaintenanceTeamRoutingModule {
}
