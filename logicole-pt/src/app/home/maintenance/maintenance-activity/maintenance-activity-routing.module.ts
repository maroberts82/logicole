import {RootModule, UIRouterModule} from '@uirouter/angular';
import {RouteConstants} from '@lc-constants/*';
import {NgModule} from '@angular/core';
import {MaintenanceActivityStates} from './maintenance-activity-states';

const activityRoutes: RootModule = {
  states: MaintenanceActivityStates,
  useHash: false,
  otherwise: RouteConstants.LOGIN.url
};

@NgModule({
  imports: [UIRouterModule.forChild(activityRoutes)],
  exports: [UIRouterModule]
})
export class MaintenanceActivityRoutingModule {
}
