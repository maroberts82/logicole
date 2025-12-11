import {NgModule} from '@angular/core';
import {CommonModule} from '@angular/common';
import {MedicalEquipmentWorkOrderSearchComponent} from './views/medical-equipment-work-order-search/medical-equipment-work-order-search.component';
import {CommonComponentsModule} from '@lc-common-components';
import {MedicalEquipmentWorkOrderService} from './services/medical-equipment-work-order.service';
import {MedicalEquipmentWorkOrderApiService} from './services/medical-equipment-work-order-api.service';
import {PipesModule} from '../../../pipes/pipes.module';
import {FormsModule} from '@angular/forms';
import {MedicalEquipmentWorkOrderDetailsComponent} from './views/medical-equipment-work-order-details/medical-equipment-work-order-details.component';
import {MedicalEquipmentWorkOrderMainTabContentComponent} from './components/medical-equipment-work-order-main-tab-content/medical-equipment-work-order-main-tab-content.component';
import {MedicalEquipmentWorkOrderWorkActionsTabContentComponent} from './components/medical-equipment-work-order-work-actions-tab-content/medical-equipment-work-order-work-actions-tab-content.component';
import {MedicalEquipmentWorkOrderPartsMaterialsTabContentComponent} from './components/medical-equipment-work-order-parts-materials-tab-content/medical-equipment-work-order-parts-materials-tab-content.component';
import {MedicalEquipmentWorkOrderEstimateTabContentComponent} from './components/medical-equipment-work-order-estimate-tab-content/medical-equipment-work-order-estimate-tab-content.component';
import {MedicalEquipmentWorkOrderNotesTabContentComponent} from './components/medical-equipment-work-order-notes-tab-content/medical-equipment-work-order-notes-tab-content.component';
import {MedicalEquipmentWorkOrderAttachmentsTabContentComponent} from './components/medical-equipment-work-order-attachments-tab-content/medical-equipment-work-order-attachments-tab-content.component';
import {MedicalEquipmentWorkOrderAssociatedRecordsTabContentComponent} from './components/medical-equipment-work-order-associated-records-tab-content/medical-equipment-work-order-associated-records-tab-content.component';
import {CoreWorkOrdersModule} from '../core-work-orders/core-work-orders.module';
import {DirectivesModule} from '../../../directives/directives.module';
import {UIRouterModule} from '@uirouter/angular';
import {MedicalEquipmentWorkOrderHeaderComponent} from './components/medical-equipment-work-order-header/medical-equipment-work-order-header.component';
import {MedicalEquipmentWorkOrderGeneralComponent} from './components/medical-equipment-work-order-general/medical-equipment-work-order-general.component';
import {MedicalEquipmentWorkOrderPersonnelComponent} from './components/medical-equipment-work-order-personnel/medical-equipment-work-order-personnel.component';
import {MedicalEquipmentWorkOrderServiceComponent} from './components/medical-equipment-work-order-service/medical-equipment-work-order-service.component';
import {MedicalEquipmentWorkOrderNewComponent} from './views/medical-equipment-work-order-new/medical-equipment-work-order-new.component';


@NgModule({
  declarations: [
    MedicalEquipmentWorkOrderSearchComponent,
    MedicalEquipmentWorkOrderDetailsComponent,
    MedicalEquipmentWorkOrderMainTabContentComponent,
    MedicalEquipmentWorkOrderWorkActionsTabContentComponent,
    MedicalEquipmentWorkOrderPartsMaterialsTabContentComponent,
    MedicalEquipmentWorkOrderEstimateTabContentComponent,
    MedicalEquipmentWorkOrderNotesTabContentComponent,
    MedicalEquipmentWorkOrderAttachmentsTabContentComponent,
    MedicalEquipmentWorkOrderAssociatedRecordsTabContentComponent,
    MedicalEquipmentWorkOrderHeaderComponent,
    MedicalEquipmentWorkOrderGeneralComponent,
    MedicalEquipmentWorkOrderPersonnelComponent,
    MedicalEquipmentWorkOrderServiceComponent,
    MedicalEquipmentWorkOrderNewComponent
  ],
  imports: [
    CommonModule,
    FormsModule,
    CommonComponentsModule.forRoot(),
    PipesModule.forRoot(),
    CoreWorkOrdersModule,
    DirectivesModule,
    UIRouterModule.forChild()
  ],
  providers: [
    MedicalEquipmentWorkOrderService,
    MedicalEquipmentWorkOrderApiService
  ],
  exports: [
    MedicalEquipmentWorkOrderSearchComponent,
    MedicalEquipmentWorkOrderDetailsComponent,
    MedicalEquipmentWorkOrderMainTabContentComponent,
    MedicalEquipmentWorkOrderWorkActionsTabContentComponent,
    MedicalEquipmentWorkOrderPartsMaterialsTabContentComponent,
    MedicalEquipmentWorkOrderEstimateTabContentComponent,
    MedicalEquipmentWorkOrderNotesTabContentComponent,
    MedicalEquipmentWorkOrderAttachmentsTabContentComponent,
    MedicalEquipmentWorkOrderAssociatedRecordsTabContentComponent,
    MedicalEquipmentWorkOrderHeaderComponent
  ]
})
export class MedicalEquipmentModule {
}
