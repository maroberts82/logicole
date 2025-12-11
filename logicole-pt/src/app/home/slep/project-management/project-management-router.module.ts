import {NgModule} from '@angular/core';
import {RootModule, UIRouterModule} from '@uirouter/angular';
import {ProjectManagementStates} from './project-management-states';

const projectManagementRoutes: RootModule = {
  states: [
    ProjectManagementStates.SLEP_PROJECT_MANAGEMENT,
    ProjectManagementStates.SLEP_ADD_PROJECT,
    ProjectManagementStates.SLEP_ADD_LOTS_TO_NEW_PROJECT,
    ProjectManagementStates.SLEP_EDIT_PROJECT,
    ProjectManagementStates.SLEP_ADD_LOTS_TO_EXISTING_PROJECT,
    ProjectManagementStates.SLEP_VERIFY_PROJECT,
    ProjectManagementStates.SLEP_VIEW_PROJECT,
    ProjectManagementStates.SLEP_BULK_UPDATE_PROJECT_LOT
  ]
};

@NgModule({
  imports: [UIRouterModule.forChild(projectManagementRoutes)],
  exports: [UIRouterModule]
})
export class ProjectManagementRouterModule {

}
