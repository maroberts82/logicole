import {NgModule} from '@angular/core';
import {CommonModule} from '@angular/common';
import {FormsModule} from '@angular/forms';
import {PipesModule} from '../../../pipes/pipes.module';
import {CommonComponentsModule} from '@lc-common-components';
import {UIRouterModule} from '@uirouter/angular';
import {DirectivesModule} from '../../../directives/directives.module';
import {MaintenanceActivityComponent} from './view/maintenance-activity/maintenance-activity.component';
import {MaintenanceActivityNewComponent} from './view/maintenance-activity-new/maintenance-activity-new.component';
import {MaintenanceActivityDetailsComponent} from './view/maintenance-activity-details/maintenance-activity-details.component';
import {MaintenanceActivityRoutingModule} from './maintenance-activity-routing.module';
import {MaintenanceActivityService} from './services/maintenance-activity.service';

@NgModule({
  declarations: [
    MaintenanceActivityComponent,
    MaintenanceActivityNewComponent,
    MaintenanceActivityDetailsComponent
  ],
  imports: [
    CommonModule,
    UIRouterModule,
    CommonComponentsModule.forRoot(),
    MaintenanceActivityRoutingModule,
    FormsModule,
    DirectivesModule,
    PipesModule
  ], providers: [
    MaintenanceActivityService
  ],

})
export class MaintenanceActivityModule {
}
