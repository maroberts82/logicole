import {NgModule} from '@angular/core';
import {CommonModule} from '@angular/common';
import {MaintenanceScheduleService} from './services/maintenance-schedule.service';
import {UIRouterModule} from '@uirouter/angular';
import {ProcedureScheduleComponent} from './components/procedure-schedule/procedure-schedule.component';
import {CommonComponentsModule} from '@lc-common-components';
import {FormsModule} from '@angular/forms';
import {PipesModule} from '../../../pipes/pipes.module';
import {MaintenanceScheduleApiService} from './services/maintenance-schedule-api.service';
import {DirectivesModule} from '../../../directives/directives.module';
import {MaintenanceScheduleComponent} from './components/maintenance-schedule/maintenance-schedule.component';
import {WorkOrderScheduleComponent} from './components/work-order-schedule/work-order-schedule.component';
import {ProcedureScheduleDetailComponent} from './views/procedure-schedule-detail/procedure-schedule-detail.component';
import {ScheduleCalendarComponent} from './components/schedule-calendar/schedule-calendar.component';
import {ScheduleCalendarService} from './services/schedule-calendar.service';
import {MaintenanceSchedulesComponent} from './views/maintenance-schedules/maintenance-schedules.component';
import {MaintenanceSchedulesBulkUpdateComponent} from './views/maintenance-schedules-bulk-update/maintenance-schedules-bulk-update.component';
import {MaintenanceSchedulesBulkUpdateConfirmComponent} from './views/maintenance-schedules-bulk-update-confirm/maintenance-schedules-bulk-update-confirm.component';
import {MaintenanceScheduleBulkUpdateService} from './services/maintenance-schedule-bulk-update.service';
import {ScheduleReviewComponent} from './components/review/schedule-review.component';
import {NewScheduleComponent} from './components/new-schedule/new-schedule.component';
import {NewNonAssetScheduleComponent} from './components/new-non-asset-schedule/new-non-asset-schedule.component';
import {EquipmentComponent} from './components/equipment/equipment.component';
import {EquipmentGroupComponent} from './components/equipment-group/equipment-group.component';
import {MaintenanceSchedulesBulkUpdateResultsComponent} from './views/maintenance-schedules-bulk-update-results/maintenance-schedules-bulk-update-results.component';
import {MaintenancePlanModule} from '../../maintenance/maintenance-plan/maintenance-plan.module';

@NgModule({
  declarations: [
    ProcedureScheduleComponent,
    MaintenanceScheduleComponent,
    WorkOrderScheduleComponent,
    ProcedureScheduleDetailComponent,
    ScheduleCalendarComponent,
    MaintenanceSchedulesComponent,
    MaintenanceSchedulesBulkUpdateComponent,
    MaintenanceSchedulesBulkUpdateConfirmComponent,
    ScheduleReviewComponent,
    NewScheduleComponent,
    NewNonAssetScheduleComponent,
    EquipmentComponent,
    EquipmentGroupComponent,
    MaintenanceSchedulesBulkUpdateResultsComponent
  ],
  imports: [
    CommonModule,
    FormsModule,
    PipesModule.forRoot(),
    CommonComponentsModule.forRoot(),
    UIRouterModule,
    DirectivesModule,
    MaintenancePlanModule
  ],
  providers: [
    MaintenanceScheduleService,
    MaintenanceScheduleApiService,
    ScheduleCalendarService,
    MaintenanceScheduleBulkUpdateService
  ],
  exports: [
    MaintenanceScheduleComponent
  ]
})
export class MaintenanceScheduleModule {
}
