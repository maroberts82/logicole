import {NgModule} from '@angular/core';
import {CommonModule, DatePipe} from '@angular/common';
import {FormsModule} from '@angular/forms';
import {CommonComponentsModule} from '@lc-common-components';
import {ProjectManagementComponent} from './project-management.component';
import {ProjectManagementRouterModule} from './project-management-router.module';
import {AddProjectComponent} from './add-project/add-project.component';
import {AddLotsToNewProjectComponent} from './add-project/add-lots-to-new-project/add-lots-to-new-project.component';
import {EditProjectComponent} from './edit-project/edit-project.component';
import {AddLotsToExistingProjectComponent} from './edit-project/add-lots-to-existing-project/add-lots-to-existing-project.component';
import {VerifyProjectComponent} from './verify-project/verify-project.component';
import {ViewProjectComponent} from './view-project/view-project.component';
import {ProjectManagementApiService} from './services/project-management-api.service';
import {ProjectManagementStateService} from './services/project-management-state.service';
import {LcSlepProjectAttachmentsComponent} from '../components/lc-slep-project-attachments/lc-slep-project-attachments.component';
import {PipesModule} from '../../../pipes/pipes.module';
import { BulkUpdateProjectLotsComponent } from './bulk-update-project-lots/bulk-update-project-lots.component';

@NgModule({
    imports: [
        CommonComponentsModule.forRoot(),
        CommonModule,
        FormsModule,
        ProjectManagementRouterModule,
        PipesModule
    ],
  declarations: [
    ProjectManagementComponent,
    AddProjectComponent,
    AddLotsToNewProjectComponent,
    EditProjectComponent,
    AddLotsToExistingProjectComponent,
    VerifyProjectComponent,
    ViewProjectComponent,
    LcSlepProjectAttachmentsComponent,
    BulkUpdateProjectLotsComponent
  ],
  exports: [
    ProjectManagementComponent,
    AddProjectComponent,
    AddLotsToNewProjectComponent,
    EditProjectComponent,
    AddLotsToExistingProjectComponent,
    VerifyProjectComponent,
    ViewProjectComponent,
    BulkUpdateProjectLotsComponent
  ],
  providers: [
    DatePipe,
    ProjectManagementApiService,
    ProjectManagementStateService
  ]
})
export class ProjectManagementModule {
}
