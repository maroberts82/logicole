import {NgModule} from '@angular/core';
import {CommonModule} from '@angular/common';
import {FormsModule} from '@angular/forms';
import {PipesModule} from '../../../pipes/pipes.module';
import {CommonComponentsModule} from '@lc-common-components';
import {UIRouterModule} from '@uirouter/angular';
import {DirectivesModule} from '../../../directives/directives.module';
import {MaintenancePlansComponent} from './view/maintenance-plans/maintenance-plans.component';
import {MaintenancePlanApiService} from './services/maintenance-plan-api.service';
import {MaintenancePlansAndSchedulesComponent} from './view/maintenance-plans-and-schedules/maintenance-plans-and-schedules.component';
import {MaintenancePlanScheduleSelectorComponent} from './component/maintenance-plan-schedule-selector/maintenance-plan-schedule-selector.component';
import {MaintenancePlanNewComponent} from './view/maintenance-plan-new/maintenance-plan-new.component';
import {MaintenancePlanDetailsComponent} from './view/maintenance-plan-details/maintenance-plan-details.component';
import {MaintenancePlanIntervalsComponent} from './component/maintenance-plan-intervals/maintenance-plan-intervals.component';
import {MaintenancePlanService} from './services/maintenance-plan.service';

@NgModule({
  declarations: [
    MaintenancePlansComponent,
    MaintenancePlansAndSchedulesComponent,
    MaintenancePlanScheduleSelectorComponent,
    MaintenancePlanNewComponent,
    MaintenancePlanDetailsComponent,
    MaintenancePlanIntervalsComponent
  ],
  imports: [
    CommonModule,
    FormsModule,
    PipesModule.forRoot(),
    CommonComponentsModule.forRoot(),
    UIRouterModule,
    DirectivesModule
  ],
  providers: [
    MaintenancePlanApiService,
    MaintenancePlanService
  ],
  exports: [
    MaintenancePlanScheduleSelectorComponent,
    MaintenancePlanIntervalsComponent
  ]
})
export class MaintenancePlanModule {
}
