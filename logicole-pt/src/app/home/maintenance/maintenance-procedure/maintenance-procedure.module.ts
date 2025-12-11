import {NgModule} from '@angular/core';
import {CommonModule} from '@angular/common';
import {MaintenanceProcedureComponent} from './maintenance-procedure.component';
import {MedicalEquipmentMaintenanceProceduresComponent} from './view/medical-equipment-maintenance-procedures/medical-equipment-maintenance-procedures.component';
import {MedicalEquipmentMaintenanceProcedureNewComponent} from './view/medical-equipment-maintenance-procedure-new/medical-equipment-maintenance-procedure-new.component';
import {CommonComponentsModule} from '@lc-common-components';
import {DirectivesModule} from '../../../directives/directives.module';
import {FormsModule} from '@angular/forms';
import {MedicalEquipmentMaintenanceProcedureDetailsComponent} from './view/medical-equipment-maintenance-procedure-details/medical-equipment-maintenance-procedure-details.component';
import {PipesModule} from '../../../pipes/pipes.module';
import {MaintenanceProcedureGeneralTabContentComponent} from './components/maintenance-procedure-general-tab-content/maintenance-procedure-general-tab-content.component';
import {MaintenanceProcedureService} from './services/maintenance-procedure.service';
import {MaintenancePlansComponent} from './components/maintenance-plans/maintenance-plans.component';
import {MedicalEquipmentMaintenanceProcedureHeaderComponent} from './components/medical-equipment-maintenance-procedure-header/medical-equipment-maintenance-procedure-header.component';
import {ProcedureCatalogedPartsComponent} from './components/procedure-cataloged-parts/procedure-cataloged-parts.component';
import {ProcedureGenericPartsComponent} from './components/procedure-generic-parts/procedure-generic-parts.component';
import {ProcedureTestEquipmentSpecialToolsComponent} from './components/procedure-test-equipment-special-tools/procedure-test-equipment-special-tools.component';
import {ProcedureMiscellaneousSuppliesComponent} from './components/procedure-miscellaneous-supplies/procedure-miscellaneous-supplies.component';
import {MaintenanceCoreModule} from '../maintenance-core/maintenance-core.module';
import {ProcedurePmTabContentComponent} from './components/procedure-pm-tab-content/procedure-pm-tab-content.component';
import {ProcedureCalibrationTabContentComponent} from './components/procedure-calibration-tab-content/procedure-calibration-tab-content.component';
import {ProcedureInspectionTabContentComponent} from './components/procedure-inspection-tab-content/procedure-inspection-tab-content.component';
import {ProcedureTasksComponent} from './components/procedure-tasks/procedure-tasks.component';
import {ProcedureSprTabContentComponent} from './components/procedure-spr-tab-content/procedure-spr-tab-content.component';
import {ProcedureCalibrationTasksComponent} from './components/procedure-calibration-tasks/procedure-calibration-tasks.component';
import {ProcedureAcceptanceTabContentComponent} from './components/procedure-acceptance-tab-content/procedure-acceptance-tab-content.component';
import {ProcedureTaskCopyComponent} from './components/procedure-task-copy/procedure-task-copy.component';
import {UIRouterModule} from '@uirouter/angular';
import {MedicalEquipmentMaintenanceProcedureChecklistComponent} from './view/medical-equipment-maintenance-procedure-checklist/medical-equipment-maintenance-procedure-checklist.component';
import {ProcedureAttachmentsComponent} from './components/procedure-attachments/procedure-attachments.component';


@NgModule({
  declarations: [
    MaintenanceProcedureComponent,
    MedicalEquipmentMaintenanceProceduresComponent,
    MedicalEquipmentMaintenanceProcedureNewComponent,
    MedicalEquipmentMaintenanceProcedureDetailsComponent,
    MaintenanceProcedureGeneralTabContentComponent,
    MedicalEquipmentMaintenanceProcedureDetailsComponent,
    MaintenancePlansComponent,
    MedicalEquipmentMaintenanceProcedureHeaderComponent,
    ProcedureCatalogedPartsComponent,
    ProcedureGenericPartsComponent,
    ProcedureTestEquipmentSpecialToolsComponent,
    ProcedureMiscellaneousSuppliesComponent,
    ProcedurePmTabContentComponent,
    ProcedureMiscellaneousSuppliesComponent,
    ProcedureInspectionTabContentComponent,
    ProcedureTasksComponent,
    ProcedureSprTabContentComponent,
    ProcedureCalibrationTabContentComponent,
    ProcedureCalibrationTasksComponent,
    ProcedureAcceptanceTabContentComponent,
    ProcedureTaskCopyComponent,
    MedicalEquipmentMaintenanceProcedureChecklistComponent,
    ProcedureAttachmentsComponent
  ],
  imports: [
    CommonModule,
    FormsModule,
    CommonComponentsModule.forRoot(),
    DirectivesModule,
    PipesModule,
    MaintenanceCoreModule,
    UIRouterModule
  ],
  providers: [
    MaintenanceProcedureService
  ],
  exports: [
    MaintenancePlansComponent,
    MedicalEquipmentMaintenanceProcedureHeaderComponent
  ]
})
export class MaintenanceProcedureModule {
}
