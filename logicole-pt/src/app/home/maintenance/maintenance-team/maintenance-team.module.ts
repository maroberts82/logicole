import {NgModule} from '@angular/core';
import {CommonModule} from '@angular/common';
import {MaintenanceTeamsComponent} from './view/maintenance-teams/maintenance-teams.component';
import {UIRouterModule} from '@uirouter/angular';
import {CommonComponentsModule} from '@lc-common-components';
import {MaintenanceTeamRoutingModule} from './maintenance-team-routing.module';
import {MaintenanceTeamNewComponent} from './view/maintenance-team-new/maintenance-team-new.component';
import {FormsModule} from '@angular/forms';
import {MaintenanceTeamDetailsComponent} from './view/maintenance-team-details/maintenance-team-details.component';
import {DirectivesModule} from '../../../directives/directives.module';
import {MaintenanceTechnicianAssignmentsComponent} from './component/maintenance-technician-assignments/maintenance-technician-assignments.component';
import {PipesModule} from '../../../pipes/pipes.module';


@NgModule({
  declarations: [
    MaintenanceTeamsComponent,
    MaintenanceTeamNewComponent,
    MaintenanceTeamDetailsComponent,
    MaintenanceTechnicianAssignmentsComponent
  ],
  imports: [
    CommonModule,
    UIRouterModule,
    CommonComponentsModule.forRoot(),
    MaintenanceTeamRoutingModule,
    FormsModule,
    DirectivesModule,
    PipesModule
  ]
})
export class MaintenanceTeamModule {
}
