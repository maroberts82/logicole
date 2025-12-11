import {NgModule} from '@angular/core';
import {RootModule, UIRouterModule} from '@uirouter/angular';
import {SiteManagementStates} from './site-management-states';

const siteManagementRoutes: RootModule = {
  states: [
    SiteManagementStates.SLEP_SITE_MANAGEMENT,
    SiteManagementStates.SLEP_ADD_SITE,
    SiteManagementStates.SLEP_EDIT_SITE
  ]
};

@NgModule({
  imports: [UIRouterModule.forChild(siteManagementRoutes)],
  exports: [UIRouterModule]
})
export class SiteManagementRouterModule {

}
