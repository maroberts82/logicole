import {ModuleWithProviders, NgModule} from '@angular/core';
import {CommonModule} from '@angular/common';
import {FormsModule} from '@angular/forms';
import {CommonComponentsModule} from '@lc-common-components';
import {UIRouterModule} from '@uirouter/angular';
import {MaintenanceProceduresComponent} from './views/maintenance-procedures/maintenance-procedures.component';
import {MaintenanceProceduresApiService} from './services/maintenance-procedures-api.service';
import {TasksComponent} from './components/tasks/tasks.component';
import {MaintenanceProcedureService} from './services/maintenance-procedure.service';
import {MaintenanceProcedureDetailComponent} from './views/maintenance-procedure-detail/maintenance-procedure-detail.component';
import {SafetyPrecautionsComponent} from './components/safety-precautions/safety-precautions.component';
import {ResourcesComponent} from './components/resources/resources.component';
import {DragDropModule} from '@angular/cdk/drag-drop';
import {ProcedureDetailHeaderComponent} from './components/procedure-detail-header/procedure-detail-header.component';
import {ToolsAndMaterialsComponent} from './components/tools-and-materials/tools-and-materials.component';
import {ReviewComponent} from './components/review/review.component';
import {PipesModule} from '../../../pipes/pipes.module';
import {DirectivesModule} from '../../../directives/directives.module';
import {InspectionComponent} from './components/in-progress-inspection/inspection.component';
import {MaintenanceProceduresBulkUpdateConfirmComponent} from './views/maintenance-procedures-bulk-update-confirm/maintenance-procedures-bulk-update-confirm.component';
import {MaintenanceProcedureBulkUpdateService} from './services/maintenance-procedure-bulk-update.service';
import {MaintenanceProceduresBulkUpdateResultsComponent} from './views/maintenance-procedures-bulk-update-results/maintenance-procedures-bulk-update-results.component';

@NgModule({
  declarations: [
    MaintenanceProceduresComponent,
    TasksComponent,
    MaintenanceProcedureDetailComponent,
    SafetyPrecautionsComponent,
    ResourcesComponent,
    ProcedureDetailHeaderComponent,
    ToolsAndMaterialsComponent,
    ReviewComponent,
    InspectionComponent,
    MaintenanceProceduresBulkUpdateConfirmComponent,
    MaintenanceProceduresBulkUpdateResultsComponent
  ],
  imports: [
    CommonModule,
    FormsModule,
    PipesModule.forRoot(),
    CommonComponentsModule.forRoot(),
    UIRouterModule.forChild(),
    DragDropModule,
    DirectivesModule
  ],
  providers: [
    MaintenanceProceduresApiService,
    MaintenanceProcedureService,
    MaintenanceProcedureBulkUpdateService
  ]
})
export class MaintenanceProceduresModule {
  public static forRoot(): ModuleWithProviders<MaintenanceProceduresModule> {
    return {
      ngModule: MaintenanceProceduresModule,
      providers: [MaintenanceProcedureService]
    };
  }
}
