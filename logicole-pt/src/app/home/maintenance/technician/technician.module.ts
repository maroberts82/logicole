import {NgModule} from '@angular/core';
import {CommonModule} from '@angular/common';
import {FormsModule} from '@angular/forms';
import {PipesModule} from '../../../pipes/pipes.module';
import {CommonComponentsModule} from '@lc-common-components';
import {DirectivesModule} from '../../../directives/directives.module';
import {TechniciansComponent} from './view/technicians/technicians.component';
import {TechnicianDetailsComponent} from './view/technician-details/technician-details.component';
import {TechnicianRoutingModule} from './technician-routing.module';
import {TechnicianNewComponent} from './view/technician-new/technician-new.component';
import {TechnicianNotesTabContentComponent} from './component/technician-notes-tab-content/technician-notes-tab-content.component';
import {TeamPreSearchComponent} from './component/team-pre-search/team-pre-search.component';
import {TechnicianTeamsComponent} from './component/technician-teams/technician-teams.component';

@NgModule({
  declarations: [
    TechniciansComponent,
    TechnicianDetailsComponent,
    TechnicianNewComponent,
    TechnicianNotesTabContentComponent,
    TechnicianTeamsComponent,
    TeamPreSearchComponent
  ],
  imports: [
    CommonModule,
    FormsModule,
    PipesModule.forRoot(),
    CommonComponentsModule.forRoot(),
    TechnicianRoutingModule,
    DirectivesModule
  ],
  providers: [],
  exports: []
})
export class TechnicianModule {
}
