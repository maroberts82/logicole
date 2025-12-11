import {RouteConstants} from '@lc-constants/*';
import {Ng2StateDeclaration} from '@uirouter/angular';
import {ProjectManagementComponent} from './project-management.component';
import {AddProjectComponent} from './add-project/add-project.component';
import {AddLotsToNewProjectComponent} from './add-project/add-lots-to-new-project/add-lots-to-new-project.component';
import {EditProjectComponent} from './edit-project/edit-project.component';
import {AddLotsToExistingProjectComponent} from './edit-project/add-lots-to-existing-project/add-lots-to-existing-project.component';
import {VerifyProjectComponent} from './verify-project/verify-project.component';
import {ViewProjectComponent} from './view-project/view-project.component';
import {BulkUpdateProjectLotsComponent} from './bulk-update-project-lots/bulk-update-project-lots.component';

export class ProjectManagementStates {

  public static SLEP_PROJECT_MANAGEMENT: Ng2StateDeclaration = {
    url: RouteConstants.SLEP_PROJECT_MANAGEMENT.url,
    name: RouteConstants.SLEP_PROJECT_MANAGEMENT.name,
    component: ProjectManagementComponent,
    data: {'route': RouteConstants.SLEP_PROJECT_MANAGEMENT}
  };
  public static SLEP_ADD_PROJECT: Ng2StateDeclaration = {
    url: RouteConstants.SLEP_ADD_PROJECT.url,
    name: RouteConstants.SLEP_ADD_PROJECT.name,
    component: AddProjectComponent,
    data: {'route': RouteConstants.SLEP_ADD_PROJECT}
  };
  public static SLEP_ADD_LOTS_TO_NEW_PROJECT: Ng2StateDeclaration = {
    url: RouteConstants.SLEP_ADD_LOTS_TO_NEW_PROJECT.url,
    name: RouteConstants.SLEP_ADD_LOTS_TO_NEW_PROJECT.name,
    component: AddLotsToNewProjectComponent,
    data: {'route': RouteConstants.SLEP_ADD_LOTS_TO_NEW_PROJECT}
  };
  public static SLEP_EDIT_PROJECT: Ng2StateDeclaration = {
    url: RouteConstants.SLEP_EDIT_PROJECT.url,
    name: RouteConstants.SLEP_EDIT_PROJECT.name,
    component: EditProjectComponent,
    data: {'route': RouteConstants.SLEP_EDIT_PROJECT},
    params: {'slepProject': null}
  };
  public static SLEP_ADD_LOTS_TO_EXISTING_PROJECT: Ng2StateDeclaration = {
    url: RouteConstants.SLEP_ADD_LOTS_TO_EXISTING_PROJECT.url,
    name: RouteConstants.SLEP_ADD_LOTS_TO_EXISTING_PROJECT.name,
    component: AddLotsToExistingProjectComponent,
    data: {'route': RouteConstants.SLEP_ADD_LOTS_TO_EXISTING_PROJECT},
    params: {'slepProject': null}
  };
  public static SLEP_VERIFY_PROJECT: Ng2StateDeclaration = {
    url: RouteConstants.SLEP_VERIFY_PROJECT.url,
    name: RouteConstants.SLEP_VERIFY_PROJECT.name,
    component: VerifyProjectComponent,
    data: {'route': RouteConstants.SLEP_VERIFY_PROJECT},
    params: {'slepProject': null}
  };
  public static SLEP_VIEW_PROJECT: Ng2StateDeclaration = {
    url: RouteConstants.SLEP_VIEW_PROJECT.url,
    name: RouteConstants.SLEP_VIEW_PROJECT.name,
    component: ViewProjectComponent,
    data: {'route': RouteConstants.SLEP_VIEW_PROJECT},
    params: {'slepProject': null}
  };
  public static SLEP_BULK_UPDATE_PROJECT_LOT: Ng2StateDeclaration = {
    url: RouteConstants.SLEP_BULK_UPDATE_PROJECT_LOTS.url,
    name: RouteConstants.SLEP_BULK_UPDATE_PROJECT_LOTS.name,
    component: BulkUpdateProjectLotsComponent,
    data: {'route': RouteConstants.SLEP_BULK_UPDATE_PROJECT_LOTS},
    params: {'slepProject': null}
  };
}
